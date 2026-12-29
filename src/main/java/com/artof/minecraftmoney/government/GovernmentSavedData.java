package com.artof.minecraftmoney.government;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * World-wide government state. The server data storage keeps this independent
 * of dimensions, and the ledger codec preserves assessments, receipts and jobs.
 */
public final class GovernmentSavedData extends SavedData {
    public static final Codec<GovernmentSavedData> CODEC =
            GovernmentLedger.CODEC.xmap(GovernmentSavedData::new, data -> data.ledger);

    public static final SavedDataType<GovernmentSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("minecraftmoney", "government"),
            GovernmentSavedData::new,
            CODEC,
            null
    );

    private final GovernmentLedger ledger;

    public GovernmentSavedData() {
        this(new GovernmentLedger());
    }

    private GovernmentSavedData(GovernmentLedger ledger) {
        this.ledger = ledger;
    }

    public static GovernmentSavedData get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public GovernmentLedger ledger() {
        return ledger;
    }

    /**
     * The ledger is mutable and intentionally small; always dirty ensures every
     * server autosave captures changes made through its domain methods.
     */
    @Override
    public boolean isDirty() {
        return true;
    }
}
