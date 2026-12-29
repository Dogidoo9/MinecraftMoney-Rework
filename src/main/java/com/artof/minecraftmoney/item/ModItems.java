package com.artof.minecraftmoney.item;

import com.artof.minecraftmoney.atm.ATMRegistry;
import com.artof.minecraftmoney.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.resources.ResourceKey;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("minecraftmoney");
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "minecraftmoney");

    public static final long COPPER_VALUE = 1L;
    public static final long SILVER_VALUE = 10L;
    public static final long GOLD_VALUE = 100L;
    public static final long PLATINUM_VALUE = 1000L;
    public static final long TEN_THOUSAND_VALUE = 10000L;
    public static final long MILLION_VALUE = 1000000L;
    public static final long TEN_MILLION_VALUE = 10000000L;
    public static final long BILLION_VALUE = 1000000000L;
    public static final long TEN_BILLION_VALUE = 10000000000L;
    public static final long TRILLION_VALUE = 1000000000000L;

    public static final DeferredItem<CoinItem> COPPER_COIN = ITEMS.registerItem("copper_coin", p -> new CoinItem(p.stacksTo(64), 1L));
    public static final DeferredItem<CoinItem> SILVER_COIN = ITEMS.registerItem("silver_coin", p -> new CoinItem(p.stacksTo(64), 10L));
    public static final DeferredItem<CoinItem> GOLD_COIN = ITEMS.registerItem("gold_coin", p -> new CoinItem(p.stacksTo(64), 100L));
    public static final DeferredItem<CoinItem> PLATINUM_COIN = ITEMS.registerItem("platinum_coin", p -> new CoinItem(p.stacksTo(64), 1000L));
    public static final DeferredItem<CoinItem> TEN_THOUSAND_COIN = ITEMS.registerItem("ten_thousand_coin", p -> new CoinItem(p.stacksTo(64), 10000L));
    public static final DeferredItem<CoinItem> MILLION_COIN = ITEMS.registerItem("million_coin", p -> new CoinItem(p.stacksTo(64), 1000000L));
    public static final DeferredItem<CoinItem> TEN_MILLION_COIN = ITEMS.registerItem("ten_million_coin", p -> new CoinItem(p.stacksTo(64), 10000000L));
    public static final DeferredItem<CoinItem> BILLION_COIN = ITEMS.registerItem("billion_coin", p -> new CoinItem(p.stacksTo(64), 1000000000L));
    public static final DeferredItem<CoinItem> TEN_BILLION_COIN = ITEMS.registerItem("ten_billion_coin", p -> new CoinItem(p.stacksTo(64), 10000000000L));
    public static final DeferredItem<CoinItem> TRILLION_COIN = ITEMS.registerItem("trillion_coin", p -> new CoinItem(p.stacksTo(64), 1000000000000L));
    public static final DeferredItem<MagicLedgerItem> MAGIC_LEDGER = ITEMS.registerItem("magic_ledger", p -> new MagicLedgerItem(p.stacksTo(1)));
    public static final DeferredItem<ShopBookItem> SHOP_BOOK = ITEMS.registerItem("shop_book", p -> new ShopBookItem(p.stacksTo(1)));

    public static final Supplier<CreativeModeTab> CURRENCY_TAB = CREATIVE_MODE_TABS.register("currency_tab", () ->
        CreativeModeTab.builder()
            .icon(() -> new ItemStack(GOLD_COIN.get()))
            .title(Component.translatable("itemGroup.minecraftmoney.currency_tab"))
            .displayItems((parameters, output) -> {
                output.accept(COPPER_COIN.get());
                output.accept(SILVER_COIN.get());
                output.accept(GOLD_COIN.get());
                output.accept(PLATINUM_COIN.get());
                output.accept(TEN_THOUSAND_COIN.get());
                output.accept(MILLION_COIN.get());
                output.accept(TEN_MILLION_COIN.get());
                output.accept(BILLION_COIN.get());
                output.accept(TEN_BILLION_COIN.get());
                output.accept(TRILLION_COIN.get());
                output.accept(ModBlocks.BANK_BLOCK_ITEM.get());
                output.accept(ModBlocks.SHOP_BLOCK_ITEM.get());
                output.accept(ModBlocks.PERSONAL_SELLER_BLOCK_ITEM.get());
                output.accept(ATMRegistry.ATM_ITEM.get());
                output.accept(MAGIC_LEDGER.get());
                output.accept(SHOP_BOOK.get());
            }).build());

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        CREATIVE_MODE_TABS.register(bus);
    }
}
