package com.artof.minecraftmoney.atm;

import com.artof.minecraftmoney.data.PlayerCurrencyData;
import com.artof.minecraftmoney.network.ATMAccountSyncPacket;
import java.util.Locale;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ATMAccounts {
    private static final long DAY_MILLIS = 86_400_000L;
    private static final double DAILY_RATE = 0.005;

    private ATMAccounts() {}

    public static BankAccountData get(Player player) {
        return player.getData(ATMRegistry.BANK_ACCOUNT);
    }

    private static void set(Player player, BankAccountData data) {
        player.setData(ATMRegistry.BANK_ACCOUNT, data);
    }

    /** Applies all completed real-world 24-hour periods, including time spent offline. */
    public static void accrue(ServerPlayer player) {
        BankAccountData account = get(player);
        long now = System.currentTimeMillis();
        if (account.lastInterestMillis() <= 0L) {
            set(player, account.withInterestClock(now));
            return;
        }
        long periods = (now - account.lastInterestMillis()) / DAY_MILLIS;
        if (periods <= 0L) return;

        double oldBalance = account.balance();
        double newBalance = oldBalance * Math.pow(1.0 + DAILY_RATE, periods);
        if (!Double.isFinite(newBalance)) newBalance = Double.MAX_VALUE;
        double earned = newBalance - oldBalance;
        long clock = account.lastInterestMillis() + periods * DAY_MILLIS;
        String note = String.format(Locale.ROOT, "Interest +%,.2f (%d day%s)",
            earned, periods, periods == 1 ? "" : "s");
        set(player, account.withInterest(newBalance, note, clock));
    }

    public static void sync(ServerPlayer player) {
        accrue(player);
        BankAccountData account = get(player);
        PacketDistributor.sendToPlayer(player, new ATMAccountSyncPacket(
            account.balance(), PlayerCurrencyData.getCurrency(player),
            String.join("\n", account.history()), account.lastInterestMillis() + DAY_MILLIS));
    }

    public static boolean transact(ServerPlayer player, boolean deposit, long amount) {
        if (amount <= 0L) return false;
        accrue(player);
        BankAccountData account = get(player);
        long wallet = PlayerCurrencyData.getCurrency(player);

        if (deposit) {
            if (wallet < amount || !Double.isFinite(account.balance() + amount)) return false;
            if (!PlayerCurrencyData.removeCurrency(player, amount)) return false;
            set(player, account.withBalance(account.balance() + amount,
                String.format(Locale.ROOT, "Deposit +%,d", amount)));
        } else {
            if (account.balance() < amount || wallet > Long.MAX_VALUE - amount) return false;
            set(player, account.withBalance(account.balance() - amount,
                String.format(Locale.ROOT, "Withdrawal -%,d", amount)));
            PlayerCurrencyData.addCurrency(player, amount);
        }
        sync(player);
        return true;
    }

    /**
     * Collects a tax bill from the ATM bank balance first, then the wallet.
     * The caller records the returned amounts in the government ledger.
     * Partial payment is supported; no balance can be driven below zero.
     */
    public static TaxPayment collectTax(ServerPlayer player, long amountDue) {
        if (amountDue < 0L) throw new IllegalArgumentException("Negative tax bill");
        if (amountDue == 0L) return new TaxPayment(0L, 0L);

        BankAccountData account = get(player);
        long bankPaid = Math.min(amountDue, withdrawable(account));
        long remaining = amountDue - bankPaid;
        long wallet = PlayerCurrencyData.getCurrency(player);
        long walletPaid = Math.min(remaining, Math.max(0L, wallet));

        if (bankPaid > 0L) {
            set(player, account.withBalance(account.balance() - bankPaid,
                String.format(Locale.ROOT, "Property tax -%,d", bankPaid)));
        }
        if (walletPaid > 0L) {
            PlayerCurrencyData.removeCurrency(player, walletPaid);
        }
        return new TaxPayment(bankPaid, walletPaid);
    }

    public record TaxPayment(long bankPaid, long walletPaid) {
        public long totalPaid() { return bankPaid + walletPaid; }
    }

    public static long withdrawable(BankAccountData account) {
        if (account.balance() >= Long.MAX_VALUE) return Long.MAX_VALUE;
        return (long)Math.floor(Math.max(0.0, account.balance()));
    }
}
