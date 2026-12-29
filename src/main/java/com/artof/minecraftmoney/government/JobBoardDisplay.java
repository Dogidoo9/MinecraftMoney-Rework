package com.artof.minecraftmoney.government;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Renders the currently open public works contracts as a floating, invisible
 * armor-stand nameplate immediately in front of each job board. The nameplate
 * is a normal synced entity, so clients see updates without opening the menu.
 */
public final class JobBoardDisplay {
    private static final String DISPLAY_TAG = "minecraftmoney_public_jobs_board_display";
    private static final int MAX_LISTED_JOBS = 5;

    private JobBoardDisplay() {}

    public static void createOrRefresh(Level level, BlockPos pos, Direction facing) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        ArmorStand display = findDisplay(serverLevel, pos);
        if (display == null) {
            display = EntityType.ARMOR_STAND.create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (display == null) return;
            display.setInvisible(true);
            display.setNoGravity(true);
            display.setInvulnerable(true);
            display.setSilent(true);
            display.setCustomNameVisible(true);
        }

        double x = pos.getX() + 0.5 + facing.getStepX() * 0.53;
        double y = pos.getY() - 1.05;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.53;
        display.setPos(x, y, z);
        display.setYRot(facing.toYRot());
        display.setCustomName(buildListing(GovernmentSavedData.get(serverLevel.getServer()).ledger()));
        if (!display.isAddedToLevel()) serverLevel.addFreshEntity(display);
    }

    public static void remove(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        ArmorStand display = findDisplay(serverLevel, pos);
        if (display != null) display.discard();
    }

    public static void removeAll(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ArmorStand display && isBoardDisplay(display)) display.discard();
        }
    }

    public static void refreshAll(ServerLevel level) {
        GovernmentLedger ledger = GovernmentSavedData.get(level.getServer()).ledger();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ArmorStand display && isBoardDisplay(display)) {
                display.setCustomName(buildListing(ledger));
            }
        }
    }

    private static ArmorStand findDisplay(ServerLevel level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(2.0);
        return level.getEntitiesOfClass(ArmorStand.class, area,
                entity -> isBoardDisplay(entity))
                .stream().findFirst().orElse(null);
    }

    private static boolean isBoardDisplay(ArmorStand display) {
        Component name = display.getCustomName();
        return display.isInvisible() && name != null
                && name.getString().startsWith("PUBLIC WORKS");
    }

    private static Component buildListing(GovernmentLedger ledger) {
        List<GovernmentLedger.Contract> open = new ArrayList<>();
        for (GovernmentLedger.Contract contract : ledger.contracts().values()) {
            if (contract.status() == GovernmentLedger.ContractStatus.OPEN) {
                open.add(contract);
                if (open.size() == MAX_LISTED_JOBS) break;
            }
        }

        if (open.isEmpty()) return Component.literal("PUBLIC WORKS\nNo jobs currently available");
        StringBuilder text = new StringBuilder("PUBLIC WORKS");
        for (GovernmentLedger.Contract contract : open) {
            text.append("\n• ").append(contract.title())
                    .append(" - ").append(contract.payout()).append(" coins");
        }
        if (ledger.contracts().values().stream()
                .filter(c -> c.status() == GovernmentLedger.ContractStatus.OPEN).count() > MAX_LISTED_JOBS) {
            text.append("\nVisit terminal for more...");
        }
        return Component.literal(text.toString());
    }
}
