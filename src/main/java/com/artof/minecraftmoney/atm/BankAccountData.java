package com.artof.minecraftmoney.atm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** Persistent player-owned ATM account. This is deliberately separate from the old per-block BankBlockEntity. */
public record BankAccountData(double balance, long lastInterestMillis, List<String> history) {
    public static final Codec<BankAccountData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.DOUBLE.optionalFieldOf("balance", 0.0).forGetter(BankAccountData::balance),
        Codec.LONG.optionalFieldOf("last_interest", 0L).forGetter(BankAccountData::lastInterestMillis),
        Codec.STRING.listOf().optionalFieldOf("history", List.of()).forGetter(BankAccountData::history)
    ).apply(instance, BankAccountData::new));

    public static BankAccountData empty() {
        return new BankAccountData(0.0, System.currentTimeMillis(), List.of());
    }

    public BankAccountData withBalance(double value, String entry, long now) {
        List<String> entries = new ArrayList<>(history);
        if (entry != null && !entry.isBlank()) entries.add(0, entry);
        if (entries.size() > 12) entries = new ArrayList<>(entries.subList(0, 12));
        return new BankAccountData(value, now, List.copyOf(entries));
    }

    public BankAccountData withInterestClock(long timestamp) {
        return new BankAccountData(balance, timestamp, history);
    }

    public BankAccountData withInterest(double newBalance, String entry, long timestamp) {
        return withBalance(newBalance, entry, timestamp);
    }
}
