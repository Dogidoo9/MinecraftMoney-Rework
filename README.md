# Minecraft Money Rework

Target: Minecraft **26.1.2**, NeoForge **26.1.2.130**, Java **25**.

This project builds a replacement JAR using the original Minecraft Money 1.1.0 JAR as its runtime base. Reworked Java classes are compiled over the original classes, while original assets, recipes, wallet currency, shops, seller blocks, and existing Personal Bank storage are retained.

## Current implementation

- Replacement mod ID remains `minecraftmoney`, version **1.1.1**.
- Existing wallet and coin system remains the currency system.
- Existing Personal Bank block retains its per-block account behavior; its screen has clearer labels and Deposit / Deposit All / Withdraw / Withdraw All controls.
- New craftable **ATM** block with a dedicated banking screen.
- Every ATM accesses the same persistent player-owned bank account.
- Deposits move existing wallet currency into the ATM account; withdrawals move it back into the existing wallet.
- ATM account earns **0.5% interest per completed real-world 24-hour period**, compounded daily.
- Interest is calculated on login and ATM access, so completed periods while offline are included.
- Interest is credited to the ATM bank account only, not the wallet.
- Account history records deposits, withdrawals, and interest entries (most recent 12 entries).

## Build status

The source is being compiled and validated by GitHub Actions. **Do not install a JAR until the latest build passes and the artifact has been checked.** A successful compile is not yet proof of a successful in-game test; the ATM, multiplayer transactions, persistence, and long-offline accrual still need to be exercised in a test world/server.

## ATM crafting

Craft with 8 iron ingots, 2 redstone dust, and 1 gold ingot:

```
III
RGR
III
```

## Compatibility

- Keep the original separate `minecraftmoney` JAR out of the mods folder when installing the replacement JAR; this replacement already contains the original mod's contents and uses the same mod ID.
- Keep IV Gas Billing installed; the replacement advertises Minecraft Money version 1.1.1, satisfying its `minecraftmoney 1.1.0+` dependency.
- Back up the world before testing. Do not use an unverified build on a live world.
