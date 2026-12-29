package com.artof.minecraftmoney.atm;

import com.artof.minecraftmoney.network.ATMAccountSyncPacket;

public final class ATMClientData {
    private static double balance;
    private static long wallet;
    private static String history = "";
    private static long nextInterestAt;

    private ATMClientData() {}

    public static void update(ATMAccountSyncPacket packet) {
        balance = packet.balance();
        wallet = packet.wallet();
        history = packet.history();
        nextInterestAt = packet.nextInterestAt();
    }

    public static double balance() { return balance; }
    public static long wallet() { return wallet; }
    public static String history() { return history; }
    public static long nextInterestAt() { return nextInterestAt; }
}
