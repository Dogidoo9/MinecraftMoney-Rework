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

    /** Applies every completed real-world 24-hour period, including periods while offline. */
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
        String note = String.format(Locale.ROOT, "Interest +%,.2f ( %d day%s )",
            earned, periods, periods == 1 ? "" : "s");
        set(player, account.withInterest(newBalance, note, clock));
    }

    public static void sync(ServerPlayer player) {
        accrue(player);
        BankAccountData account = get(player);
        String history = String.join("\n", account.history());
        PacketDistributor.sendToPlayer(player,
            new ATMAccountSyncPacket(account.balance(), PlayerCurrencyData.getCurrency(player), history,
                account.lastInterestMillis() + DAY_MILLIS));
    }

    public static boolean transact(ServerPlayer player, boolean deposit, long amount) {
        if (amount <= 0L) return false;
        accrue(player);
        BankAccountData account = get(player);
        long wallet = PlayerCurrencyData.getCurrency(player);
        long now = System.currentTimeMillis();

        if (deposit) {
            if (wallet < amount || !Double.isFinite(account.balance() + amount)) return false;
            if (!PlayerCurrencyData.removeCurrency(player, amount)) return false;
            set(player, account.withBalance(account.balance() + amount,
                String.format(Locale.ROOT, "Deposit +%,d", amount), now));
        } else {
            if (account.balance() < amount || wallet > Long.MAX_VALUE - amount) return false;
            if (account.balance() - amount < 0.0) return false;
            set(player, account.withBalance(account.balance() - amount,
                String.format(Locale.ROOT, "Withdrawal -%,d", amount), now));
            PlayerCurrencyData.addCurrency(player, amount);
        }
        sync(player);
        return true;
    }

    public static long withdrawable(BankAccountData account) {
        if (account.balance() >= Long.MAX_VALUE) return Long.MAX_VALUE;
        return (long)Math.floor(Math.max(0.0, account.balance()));
    }
}
