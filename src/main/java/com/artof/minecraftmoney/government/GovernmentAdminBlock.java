package com.artof.minecraftmoney.government;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class GovernmentAdminBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<GovernmentAdminBlock> CODEC = simpleCodec(GovernmentAdminBlock::new);

    @Override
    public MapCodec<GovernmentAdminBlock> codec() {
        return CODEC;
    }

    public GovernmentAdminBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
        if (!serverPlayer.level().getServer().getPlayerList().isOp(serverPlayer.nameAndId())) {
            serverPlayer.sendSystemMessage(Component.literal("Government administration requires operator permission."));
            return InteractionResult.CONSUME;
        }
        MenuProvider provider = new SimpleMenuProvider((id, inv, p) -> new GovernmentAdminMenu(id, inv, pos),
            Component.literal("Government Administration"));
        serverPlayer.openMenu(provider, pos);
        GovernmentSavedData.get(serverPlayer.level().getServer()).ledger().contracts().values().stream()
            .filter(c -> c.status() == GovernmentLedger.ContractStatus.SUBMITTED)
            .forEach(c -> serverPlayer.sendSystemMessage(Component.literal("Submitted job: " + c.title()
                + " — payout " + c.payout() + " coins. Enter this exact title to approve/reject.")));
        return InteractionResult.SUCCESS_SERVER;
    }
}
