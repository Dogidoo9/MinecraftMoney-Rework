package com.artof.minecraftmoney.atm;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ATMRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("minecraftmoney");
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("minecraftmoney");
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "minecraftmoney");
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "minecraftmoney");

    public static final Supplier<ATMBlock> ATM_BLOCK =
        BLOCKS.registerBlock("atm", ATMBlock::new, p -> p.strength(3.0F, 6.0F));
    public static final Supplier<BlockItem> ATM_ITEM =
        ITEMS.registerSimpleBlockItem(ATM_BLOCK, () -> new Item.Properties());
    public static final Supplier<MenuType<ATMMenu>> ATM_MENU =
        MENUS.register("atm_menu", () -> IMenuTypeExtension.create(ATMMenu::new));
    public static final Supplier<AttachmentType<BankAccountData>> BANK_ACCOUNT =
        ATTACHMENTS.register("atm_bank_account",
            () -> AttachmentType.builder(BankAccountData::empty).serialize(BankAccountData.CODEC).build());

    private ATMRegistry() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        MENUS.register(bus);
        ATTACHMENTS.register(bus);
        ATMNetwork.register(bus);
    }
}
