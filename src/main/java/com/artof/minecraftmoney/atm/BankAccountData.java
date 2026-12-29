package com.artof.minecraftmoney.atm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** Persistent player-owned ATM account, separate from the original per-block bank. */
public record BankAccountData(double balance, long lastInterestMillis, List<String> history) {
    public static final MapCodec<BankAccountData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.DOUBLE.optionalFieldOf("balance", 0.0).forGetter(BankAccountData::balance),
        Codec.LONG.optionalFieldOf("last_interest", 0L).forGetter(BankAccountData::lastInterestMillis),
        Codec.STRING.listOf().optionalFieldOf("history", List.of()).forGetter(BankAccountData::history)
    ).apply(instance, BankAccountData::new));

    public static BankAccountData empty() {
        return new BankAccountData(0.0, System.currentTimeMillis(), List.of());
    }

    public BankAccountData withBalance(double value, String entry) {
        List<String> entries = new ArrayList<>(history);
        if (entry != null && !entry.isBlank()) entries.add(0, entry);
        if (entries.size() > 12) entries = new ArrayList<>(entries.subList(0, 12));
        return new BankAccountData(value, lastInterestMillis, List.copyOf(entries));
    }

    public BankAccountData withInterestClock(long timestamp) {
        return new BankAccountData(balance, timestamp, history);
    }

    public BankAccountData withInterest(double newBalance, String entry, long timestamp) {
        List<String> entries = new ArrayList<>(history);
        if (entry != null && !entry.isBlank()) entries.add(0, entry);
        if (entries.size() > 12) entries = new ArrayList<>(entries.subList(0, 12));
        return new BankAccountData(newBalance, timestamp, List.copyOf(entries));
    }
}
