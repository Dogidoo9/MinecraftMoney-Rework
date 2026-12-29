package com.artof.minecraftmoney.government;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;

public class GovernmentAdminMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final int[] syncedTreasury = new int[2];
    private final ContainerData treasuryData = new ContainerData() {
        @Override public int get(int index) {
            if (index < 0 || index > 1) return 0;
            if (inventoryPlayer.player.level().getServer() == null) return syncedTreasury[index];
            long balance = GovernmentSavedData.get(inventoryPlayer.player.level().getServer()).ledger().treasury();
            return index == 0 ? (int) balance : (int) (balance >>> 32);
        }
        @Override public void set(int index, int value) { syncedTreasury[index] = value; }
        @Override public int getCount() { return 2; }
    };
    private final Inventory inventoryPlayer;

    public GovernmentAdminMenu(int id, Inventory inventory, FriendlyByteBuf data) { this(id, inventory, data.readBlockPos()); }
    public GovernmentAdminMenu(int id, Inventory inventory, BlockPos pos) {
        super(GovernmentRegistry.ADMIN_MENU.get(), id);
        this.pos = pos;
        this.inventoryPlayer = inventory;
        addDataSlots(treasuryData);
    }
    public BlockPos getPos() { return pos; }
    public long getTreasuryBalance() {
        return ((long) treasuryData.get(1) << 32) | (treasuryData.get(0) & 0xffffffffL);
    }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) {
        return player.level().getBlockState(pos).is(GovernmentRegistry.ADMIN_BLOCK.get())
            && player.distanceToSqr(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5) <= 64.0;
    }
}
