package com.artof.minecraftmoney.atm;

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

public class ATMBlock extends Block {
    public ATMBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;

        ATMAccounts.accrue(serverPlayer);
        MenuProvider provider = new SimpleMenuProvider(
            (id, inventory, ignored) -> new ATMMenu(id, inventory, pos),
            Component.literal("ATM")
        );
        serverPlayer.openMenu(provider, pos);
        ATMAccounts.sync(serverPlayer);
        return InteractionResult.SUCCESS_SERVER;
    }
}
