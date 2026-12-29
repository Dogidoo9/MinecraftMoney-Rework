package com.artof.minecraftmoney;

import com.artof.minecraftmoney.atm.ATMRegistry;
import com.artof.minecraftmoney.atm.ATMAccounts;
import com.artof.minecraftmoney.government.GovernmentLedger;
import com.artof.minecraftmoney.government.GovernmentSavedData;
import com.artof.minecraftmoney.government.GovernmentRegistry;
import com.artof.minecraftmoney.block.ModBlocks;
import com.artof.minecraftmoney.block.entity.ModBlockEntities;
import com.artof.minecraftmoney.command.CurrencyCommand;
import com.artof.minecraftmoney.config.ShopConfig;
import com.artof.minecraftmoney.data.OfflineEarningsManager;
import com.artof.minecraftmoney.data.PlayerCurrencyData;
import com.artof.minecraftmoney.item.ModItems;
import com.artof.minecraftmoney.menu.ModMenuTypes;
import com.artof.minecraftmoney.network.NetworkHandler;
import com.artof.minecraftmoney.network.SyncCurrencyPacket;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("minecraftmoney")
public class MinecraftMoney {
    public static final String MOD_ID = "minecraftmoney";
    public static final Logger LOGGER = LoggerFactory.getLogger("minecraftmoney");

    public MinecraftMoney(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Initializing Minecraft Money with shared ATM banking");
        modContainer.registerConfig(ModConfig.Type.COMMON, (IConfigSpec)ShopConfig.SPEC, "minecraftmoney-shop.toml");
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        PlayerCurrencyData.register(modEventBus);
        NetworkHandler.register(modEventBus);
        ATMRegistry.register(modEventBus);
        GovernmentRegistry.register(modEventBus);
        modEventBus.addListener(this::registerCapabilities);
        NeoForge.EVENT_BUS.register(this);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.PERSONAL_SELLER_BLOCK_ENTITY.get(), WorldlyContainerWrapper::new);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PERSONAL_SELLER_BLOCK_ENTITY.get(),
            (blockEntity, side) -> blockEntity.getEnergyHandler());
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CurrencyCommand.register((CommandDispatcher<CommandSourceStack>)event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        ShopConfig.loadEnchantedBooksFromRegistry((RegistryAccess)event.getServer().registryAccess());
        for (net.minecraft.server.level.ServerLevel serverLevel : event.getServer().getAllLevels()) {
            com.artof.minecraftmoney.government.JobBoardDisplay.removeAll(serverLevel);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            GovernmentLedger government = GovernmentSavedData.get(player.level().getServer()).ledger();
            long taxDue = government.amountDue(player.getUUID(), System.currentTimeMillis());
            if (taxDue > 0L) {
                ATMAccounts.TaxPayment payment = ATMAccounts.collectTax(player, taxDue);
                GovernmentLedger.TaxReceipt receipt = government.recordCollection(
                    player.getUUID(), payment.bankPaid(), payment.walletPaid(), System.currentTimeMillis());
                player.sendSystemMessage(Component.literal("§6[Government] Property tax due: "
                    + receipt.taxDue() + " | paid: " + payment.totalPaid()
                    + " | arrears: " + receipt.remaining()));
            }
            long currency = PlayerCurrencyData.getCurrency(player);
            OfflineEarningsManager manager = OfflineEarningsManager.get(player.level().getServer());
            long pending = manager.claimEarnings(player.getUUID());
            if (pending > 0L) {
                PlayerCurrencyData.addCurrency(player, pending);
                currency += pending;
                player.sendSystemMessage(Component.literal("§a[Personal Seller] §eYou earned §6" + pending + " coins§e while offline!"));
            }
            PacketDistributor.sendToPlayer(player, (CustomPacketPayload)new SyncCurrencyPacket(currency),
                new CustomPacketPayload[0]);
            com.artof.minecraftmoney.atm.ATMAccounts.sync(player);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, (CustomPacketPayload)new SyncCurrencyPacket(PlayerCurrencyData.getCurrency(player)),
                new CustomPacketPayload[0]);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, (CustomPacketPayload)new SyncCurrencyPacket(PlayerCurrencyData.getCurrency(player)),
                new CustomPacketPayload[0]);
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            long currency = PlayerCurrencyData.getCurrency(player);
            if (currency > 0L) {
                dropCoinsAtLocation(player, currency);
                PlayerCurrencyData.setCurrency(player, 0L);
            }
        }
    }

    private void dropCoinsAtLocation(ServerPlayer player, long amount) {
        long remaining = amount;
        int trillion = (int)(remaining / 1_000_000_000_000L);
        int tenBillion = (int)((remaining %= 1_000_000_000_000L) / 10_000_000_000L);
        int billion = (int)((remaining %= 10_000_000_000L) / 1_000_000_000L);
        int tenMillion = (int)((remaining %= 1_000_000_000L) / 10_000_000L);
        int million = (int)((remaining %= 10_000_000L) / 1_000_000L);
        int tenThousand = (int)((remaining %= 1_000_000L) / 10_000L);
        int platinum = (int)((remaining %= 10_000L) / 1_000L);
        int gold = (int)((remaining %= 1_000L) / 100L);
        int silver = (int)((remaining %= 100L) / 10L);
        int copper = (int)(remaining % 10L);
        dropCoinStacks(player, ModItems.TRILLION_COIN.get(), trillion);
        dropCoinStacks(player, ModItems.TEN_BILLION_COIN.get(), tenBillion);
        dropCoinStacks(player, ModItems.BILLION_COIN.get(), billion);
        dropCoinStacks(player, ModItems.TEN_MILLION_COIN.get(), tenMillion);
        dropCoinStacks(player, ModItems.MILLION_COIN.get(), million);
        dropCoinStacks(player, ModItems.TEN_THOUSAND_COIN.get(), tenThousand);
        dropCoinStacks(player, ModItems.PLATINUM_COIN.get(), platinum);
        dropCoinStacks(player, ModItems.GOLD_COIN.get(), gold);
        dropCoinStacks(player, ModItems.SILVER_COIN.get(), silver);
        dropCoinStacks(player, ModItems.COPPER_COIN.get(), copper);
    }

    private void dropCoinStacks(ServerPlayer player, Item coinItem, int count) {
        while (count > 0) {
            int stackSize = Math.min(count, 64);
            ItemStack stack = new ItemStack((ItemLike)coinItem, stackSize);
            ItemEntity entity = new ItemEntity((Level)player.level(), player.getX(), player.getY() + 0.5, player.getZ(), stack);
            entity.setPickUpDelay(40);
            player.level().addFreshEntity((Entity)entity);
            count -= stackSize;
        }
    }
}
