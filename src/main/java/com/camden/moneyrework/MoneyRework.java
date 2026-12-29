package com.camden.moneyrework;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the GitHub-built rework project.
 *
 * The original Minecraft Money mod remains installed alongside this project.
 * This initial commit intentionally does not register replacement screens or an ATM yet:
 * those need to be implemented against the exact 26.1.2 menu/network APIs and tested in-game.
 */
@Mod(MoneyRework.MOD_ID)
public final class MoneyRework {
    public static final String MOD_ID = "money_rework";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public MoneyRework(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Minecraft Money Rework foundation loaded. Original Minecraft Money is required.");
    }
}
