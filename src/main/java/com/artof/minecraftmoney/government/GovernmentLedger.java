package com.artof.minecraftmoney.government;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Server-side domain model for government finances. All monetary values are whole
 * coins; weekly tax rates are basis points (1 = 0.01%, 100 = 1.00%).
 *
 * This class deliberately contains no client state. Callers must enforce operator
 * permissions and persist snapshots through the server's saved-data mechanism.
 */
public final class GovernmentLedger {
    public static final int MIN_WEEKLY_RATE_BPS = 0;
    public static final int MAX_WEEKLY_RATE_BPS = 100;
    public static final long WEEK_MILLIS = 7L * 24L * 60L * 60L * 1000L;

    public enum ContractStatus { OPEN, ACCEPTED, SUBMITTED, APPROVED, REJECTED, CANCELLED }

    private static final Codec<UUID> UUID_CODEC = Codec.STRING.xmap(UUID::fromString, UUID::toString);
    private static final Codec<ContractStatus> STATUS_CODEC =
            Codec.STRING.xmap(ContractStatus::valueOf, ContractStatus::name);

    public static final Codec<TaxAssessment> ASSESSMENT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUID_CODEC.fieldOf("player").forGetter(TaxAssessment::playerId),
            Codec.LONG.fieldOf("value").forGetter(TaxAssessment::propertyValue),
            Codec.INT.fieldOf("rate_bps").forGetter(TaxAssessment::weeklyRateBps),
            Codec.LONG.fieldOf("next_due").forGetter(TaxAssessment::nextDueMillis),
            Codec.LONG.fieldOf("arrears").forGetter(TaxAssessment::arrears)
    ).apply(instance, TaxAssessment::new));

    public static final Codec<TaxReceipt> RECEIPT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUID_CODEC.fieldOf("player").forGetter(TaxReceipt::playerId),
            Codec.LONG.fieldOf("assessed_value").forGetter(TaxReceipt::assessedValue),
            Codec.INT.fieldOf("rate_bps").forGetter(TaxReceipt::rateBps),
            Codec.LONG.fieldOf("tax_due").forGetter(TaxReceipt::taxDue),
            Codec.LONG.fieldOf("bank_paid").forGetter(TaxReceipt::bankPaid),
            Codec.LONG.fieldOf("wallet_paid").forGetter(TaxReceipt::walletPaid),
            Codec.LONG.fieldOf("remaining").forGetter(TaxReceipt::remaining),
            Codec.LONG.fieldOf("timestamp").forGetter(TaxReceipt::timestamp)
    ).apply(instance, TaxReceipt::new));

    public static final Codec<Contract> CONTRACT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUID_CODEC.fieldOf("id").forGetter(Contract::id),
            Codec.STRING.fieldOf("title").forGetter(Contract::title),
            Codec.STRING.fieldOf("description").forGetter(Contract::description),
            UUID_CODEC.optionalFieldOf("worker").forGetter(c -> java.util.Optional.ofNullable(c.workerId())),
            Codec.LONG.fieldOf("payout").forGetter(Contract::payout),
            STATUS_CODEC.fieldOf("status").forGetter(Contract::status),
            Codec.LONG.fieldOf("created_at").forGetter(Contract::createdAt),
            Codec.LONG.fieldOf("submitted_at").forGetter(Contract::submittedAt)
    ).apply(instance, (id, title, description, worker, payout, status, created, submitted) ->
            new Contract(id, title, description, worker.orElse(null), payout, status, created, submitted)));

    public static final Codec<GovernmentLedger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.optionalFieldOf("treasury", 0L).forGetter(GovernmentLedger::treasury),
            ASSESSMENT_CODEC.listOf().optionalFieldOf("assessments", List.of())
                    .forGetter(l -> new ArrayList<>(l.assessments().values())),
            CONTRACT_CODEC.listOf().optionalFieldOf("contracts", List.of())
                    .forGetter(l -> new ArrayList<>(l.contracts().values())),
            RECEIPT_CODEC.listOf().optionalFieldOf("tax_history", List.of()).forGetter(GovernmentLedger::taxHistory),
            Codec.STRING.listOf().optionalFieldOf("finance_history", List.of()).forGetter(GovernmentLedger::financeHistory)
    ).apply(instance, GovernmentLedger::fromSavedState));

    private static GovernmentLedger fromSavedState(long treasury, List<TaxAssessment> assessments,
            List<Contract> contracts, List<TaxReceipt> receipts, List<String> finance) {
        GovernmentLedger ledger = new GovernmentLedger();
        ledger.treasury = Math.max(0L, treasury);
        for (TaxAssessment assessment : assessments) ledger.assessments.put(assessment.playerId(), assessment);
        for (Contract contract : contracts) ledger.contracts.put(contract.id(), contract);
        ledger.taxHistory.addAll(receipts);
        ledger.financeHistory.addAll(finance);
        return ledger;
    }


    public record TaxAssessment(UUID playerId, long propertyValue, int weeklyRateBps,
                                long nextDueMillis, long arrears) {
        public TaxAssessment {
            if (playerId == null || propertyValue < 0 || weeklyRateBps < 0
                    || weeklyRateBps > MAX_WEEKLY_RATE_BPS || nextDueMillis < 0 || arrears < 0)
                throw new IllegalArgumentException("Invalid tax assessment");
        }
        public long weeklyTax() {
            // BigInteger avoids overflow for large valuations; round to nearest whole coin.
            java.math.BigInteger numerator = java.math.BigInteger.valueOf(propertyValue)
                    .multiply(java.math.BigInteger.valueOf(weeklyRateBps));
            return numerator.add(java.math.BigInteger.valueOf(5000))
                    .divide(java.math.BigInteger.valueOf(10000)).min(
                            java.math.BigInteger.valueOf(Long.MAX_VALUE)).longValue();
        }
    }

    public record TaxReceipt(UUID playerId, long assessedValue, int rateBps, long taxDue,
                             long bankPaid, long walletPaid, long remaining, long timestamp) {}
    public record Contract(UUID id, String title, String description, UUID workerId,
                           long payout, ContractStatus status, long createdAt, long submittedAt) {
        public Contract {
            if (id == null || title == null || title.isBlank() || description == null
                    || payout <= 0 || status == null || createdAt < 0)
                throw new IllegalArgumentException("Invalid public works contract");
        }
        public Contract withStatus(ContractStatus next, UUID worker, long submitted) {
            return new Contract(id, title, description, worker, payout, next, createdAt, submitted);
        }
    }

    private long treasury;
    private final Map<UUID, TaxAssessment> assessments = new LinkedHashMap<>();
    private final Map<UUID, Contract> contracts = new LinkedHashMap<>();
    private final List<TaxReceipt> taxHistory = new ArrayList<>();
    private final List<String> financeHistory = new ArrayList<>();

    public synchronized long treasury() { return treasury; }
    public synchronized Map<UUID, TaxAssessment> assessments() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(assessments));
    }
    public synchronized Map<UUID, Contract> contracts() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(contracts));
    }
    public synchronized List<TaxReceipt> taxHistory() { return List.copyOf(taxHistory); }
    public synchronized List<String> financeHistory() { return List.copyOf(financeHistory); }

    /** Deposits funds into the government account without allowing the balance to be overwritten. */
    public synchronized void depositTreasury(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be greater than zero");
        if (treasury > Long.MAX_VALUE - amount)
            throw new IllegalStateException("Government treasury cannot hold more than its maximum balance");
        treasury += amount;
        financeHistory.add("Government treasury deposit " + amount);
    }

    /** Adds a voluntary player donation directly to the public treasury. */
    public synchronized void donate(long amount, String donorName) {
        if (amount <= 0) throw new IllegalArgumentException("Donation must be greater than zero");
        if (treasury > Long.MAX_VALUE - amount) throw new IllegalStateException("Government treasury is at its maximum balance");
        treasury += amount;
        String donor = donorName == null || donorName.isBlank() ? "Unknown player" : donorName;
        financeHistory.add("Donation " + amount + " from " + donor);
    }

    public synchronized TaxAssessment setAssessment(UUID player, long value, int rateBps,
                                                     long firstDueMillis) {
        TaxAssessment old = assessments.get(player);
        long due = old == null ? firstDueMillis : old.nextDueMillis();
        TaxAssessment updated = new TaxAssessment(player, value, rateBps, due,
                old == null ? 0 : old.arrears());
        assessments.put(player, updated);
        return updated;
    }

    /** Returns the tax amount to collect for each elapsed weekly cycle, including arrears. */
    public synchronized long amountDue(UUID player, long now) {
        TaxAssessment a = assessments.get(player);
        if (a == null || now < a.nextDueMillis()) return a == null ? 0 : a.arrears();
        long cycles = 1L + (now - a.nextDueMillis()) / WEEK_MILLIS;
        long weekly = a.weeklyTax();
        long accrued;
        try { accrued = Math.multiplyExact(weekly, cycles); }
        catch (ArithmeticException ex) { accrued = Long.MAX_VALUE; }
        try { return Math.addExact(accrued, a.arrears()); }
        catch (ArithmeticException ex) { return Long.MAX_VALUE; }
    }

    /**
     * Applies a collection result after the caller has withdrawn bank funds first,
     * then wallet funds. Unpaid tax is retained as arrears and the due date advances
     * by every elapsed weekly cycle, so logging in late cannot erase obligations.
     */
    public synchronized TaxReceipt recordCollection(UUID player, long bankPaid, long walletPaid,
                                                     long now) {
        if (bankPaid < 0 || walletPaid < 0) throw new IllegalArgumentException("Negative payment");
        TaxAssessment a = assessments.get(player);
        if (a == null) throw new IllegalStateException("No tax assessment");
        long due = amountDue(player, now);
        long paid;
        try { paid = Math.addExact(bankPaid, walletPaid); }
        catch (ArithmeticException ex) { paid = Long.MAX_VALUE; }
        if (paid > due) throw new IllegalArgumentException("Payment exceeds amount due");
        long remaining = due - paid;
        long cycles = now < a.nextDueMillis() ? 0 : 1 + (now - a.nextDueMillis()) / WEEK_MILLIS;
        long nextDue;
        try { nextDue = Math.addExact(a.nextDueMillis(), Math.multiplyExact(cycles, WEEK_MILLIS)); }
        catch (ArithmeticException ex) { nextDue = Long.MAX_VALUE; }
        assessments.put(player, new TaxAssessment(player, a.propertyValue(), a.weeklyRateBps(),
                nextDue, remaining));
        treasury = safeAdd(treasury, paid);
        TaxReceipt receipt = new TaxReceipt(player, a.propertyValue(), a.weeklyRateBps(),
                due, bankPaid, walletPaid, remaining, now);
        taxHistory.add(receipt);
        financeHistory.add("Tax collection " + player + ": due " + due + ", bank "
                + bankPaid + ", wallet " + walletPaid + ", arrears " + remaining);
        return receipt;
    }

    /** Reserves contract funds immediately; rejected/cancelled jobs refund the reserve. */
    public synchronized Contract publishContract(String title, String description,
                                                   long payout, long now) {
        if (payout <= 0 || treasury < payout) throw new IllegalStateException("Insufficient government funds");
        Contract c = new Contract(UUID.randomUUID(), title, description, null, payout,
                ContractStatus.OPEN, now, 0);
        treasury -= payout;
        contracts.put(c.id(), c);
        financeHistory.add("Reserved " + payout + " for public works: " + title);
        return c;
    }

    public synchronized Contract accept(UUID id, UUID worker) {
        Contract c = require(id);
        if (c.status() != ContractStatus.OPEN) throw new IllegalStateException("Contract is not open");
        Contract next = c.withStatus(ContractStatus.ACCEPTED, worker, 0);
        contracts.put(id, next);
        return next;
    }

    public synchronized Contract submit(UUID id, UUID worker, long now) {
        Contract c = require(id);
        if (c.status() != ContractStatus.ACCEPTED || !worker.equals(c.workerId()))
            throw new IllegalStateException("Contract is not assigned to this worker");
        Contract next = c.withStatus(ContractStatus.SUBMITTED, worker, now);
        contracts.put(id, next);
        return next;
    }

    /** Returns the approved payout; caller must credit it exactly once to the worker wallet. */
    public synchronized long approve(UUID id) {
        Contract c = require(id);
        if (c.status() != ContractStatus.SUBMITTED) throw new IllegalStateException("Contract is not awaiting review");
        contracts.put(id, c.withStatus(ContractStatus.APPROVED, c.workerId(), c.submittedAt()));
        financeHistory.add("Approved public works payout " + c.payout() + " for " + c.workerId());
        return c.payout();
    }

    public synchronized void reject(UUID id) {
        Contract c = require(id);
        if (c.status() != ContractStatus.SUBMITTED) throw new IllegalStateException("Contract is not awaiting review");
        contracts.put(id, c.withStatus(ContractStatus.REJECTED, c.workerId(), c.submittedAt()));
        treasury = safeAdd(treasury, c.payout());
        financeHistory.add("Refunded rejected contract reserve " + c.payout() + " for " + c.title());
    }

    public synchronized void cancel(UUID id) {
        Contract c = require(id);
        if (c.status() != ContractStatus.OPEN) throw new IllegalStateException("Only open contracts can be cancelled");
        contracts.put(id, c.withStatus(ContractStatus.CANCELLED, null, 0));
        treasury = safeAdd(treasury, c.payout());
        financeHistory.add("Refunded cancelled contract reserve " + c.payout() + " for " + c.title());
    }

    private Contract require(UUID id) {
        Contract c = contracts.get(id);
        if (c == null) throw new IllegalArgumentException("Unknown contract");
        return c;
    }

    private static long safeAdd(long a, long b) {
        try { return Math.addExact(a, b); }
        catch (ArithmeticException ex) { return Long.MAX_VALUE; }
    }
}
