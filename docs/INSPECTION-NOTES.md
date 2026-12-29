# Binary inspection notes — minecraftmoney-1.1.0.jar

The supplied JAR metadata declares Minecraft 26.1.2 and NeoForge `[26.1.2.43-beta,)`.

The bank screen class extends `AbstractContainerScreen<BankMenu>` and has methods `init`, `containerTick`, `extractContents`, `extractLabels`, `extractTooltip`, and `keyPressed`. The bank menu and packet classes are present. The screen is therefore opening and rendering at least some controls, consistent with the user's screenshot; the issue is not simply an absent bank menu class.

The bank action packet is `BankActionPacket(BlockPos, boolean, long)`. Its server handler must be tested to establish whether the four UI controls actually perform transactions. Do not claim that button functionality is repaired until a client/server test verifies wallet debit/credit and bank balance changes.

The original Personal Bank block is explicitly not to be redesigned or repurposed for the new ATM account system.
