package com.artof.minecraftmoney.government;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class GovernmentDonationMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    public GovernmentDonationMenu(int id, Inventory inventory, FriendlyByteBuf data) { this(id, inventory, data.readBlockPos()); }
    public GovernmentDonationMenu(int id, Inventory inventory, BlockPos pos) {
        super(GovernmentRegistry.DONATION_MENU.get(), id);
        this.pos = pos;
    }
    public BlockPos getPos() { return pos; }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) {
        return player.level().getBlockState(pos).is(GovernmentRegistry.DONATION_BLOCK.get())
            && player.distanceToSqr(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5) <= 64.0;
    }
}
