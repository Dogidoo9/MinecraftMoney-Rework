package com.artof.minecraftmoney.government;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class GovernmentAdminBlock extends Block {
    public GovernmentAdminBlock(BlockBehaviour.Properties properties) { super(properties); }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
        if (!serverPlayer.level().getServer().getPlayerList().isOp(serverPlayer.getGameProfile())) {
            serverPlayer.sendSystemMessage(Component.literal("Government administration requires operator permission."));
            return InteractionResult.CONSUME;
        }
        MenuProvider provider = new SimpleMenuProvider((id, inv, p) -> new GovernmentAdminMenu(id, inv, pos),
            Component.literal("Government Administration"));
        serverPlayer.openMenu(provider, pos);
        return InteractionResult.SUCCESS_SERVER;
    }
}
