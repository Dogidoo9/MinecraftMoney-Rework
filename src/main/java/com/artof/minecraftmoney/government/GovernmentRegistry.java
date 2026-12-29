package com.artof.minecraftmoney.government;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class GovernmentRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("minecraftmoney");
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("minecraftmoney");
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "minecraftmoney");

    public static final Supplier<GovernmentAdminBlock> ADMIN_BLOCK =
        BLOCKS.registerBlock("government_admin", GovernmentAdminBlock::new, p -> p.strength(4.0F));
    public static final Supplier<BlockItem> ADMIN_ITEM = ITEMS.registerSimpleBlockItem("government_admin", ADMIN_BLOCK);
    public static final Supplier<JobBoardBlock> JOB_BOARD_BLOCK =
        BLOCKS.registerBlock("public_jobs_terminal", JobBoardBlock::new, p -> p.strength(3.0F));
    public static final Supplier<BlockItem> JOB_BOARD_ITEM = ITEMS.registerSimpleBlockItem("public_jobs_terminal", JOB_BOARD_BLOCK);
    public static final Supplier<GovernmentDonationBlock> DONATION_BLOCK =
        BLOCKS.registerBlock("government_donation_terminal", GovernmentDonationBlock::new, p -> p.strength(3.0F));
    public static final Supplier<BlockItem> DONATION_ITEM = ITEMS.registerSimpleBlockItem("government_donation_terminal", DONATION_BLOCK);

    public static final Supplier<MenuType<GovernmentAdminMenu>> ADMIN_MENU =
        MENUS.register("government_admin_menu", () -> IMenuTypeExtension.create(GovernmentAdminMenu::new));
    public static final Supplier<MenuType<PublicJobsMenu>> JOBS_MENU =
        MENUS.register("public_jobs_menu", () -> IMenuTypeExtension.create(PublicJobsMenu::new));
    public static final Supplier<MenuType<GovernmentDonationMenu>> DONATION_MENU =
        MENUS.register("government_donation_menu", () -> IMenuTypeExtension.create(GovernmentDonationMenu::new));

    private GovernmentRegistry() {}
    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); MENUS.register(bus);
    }
}
