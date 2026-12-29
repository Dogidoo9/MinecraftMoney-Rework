package com.artof.minecraftmoney.atm;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ATMBlock extends Block {
    public ATMBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    // The ATM model is inset from the block's outer edges. Do not let Minecraft
    // treat the whole block as an opaque cube when culling neighboring block faces.
    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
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
