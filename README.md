# Minecraft Money Rework — GitHub Build Foundation

Target: Minecraft **26.1.2**, NeoForge **26.1.2.130**, Java **25**.

This repository is the reproducible GitHub Actions build foundation for the rework. It includes the exact `minecraftmoney-1.1.0.jar` supplied for inspection as a compile-time API reference.

## Important status — foundation, not the finished rework

This first build package proves the Java 25 / NeoForge 26.1.2 GitHub build pipeline and preserves the supplied dependency. It does **not** yet repair the original screens, add the ATM, or implement the 0.5% daily interest system. The built `money_rework` JAR is a small companion foundation, not a replacement for `minecraftmoney-1.1.0.jar`.

I am keeping this distinction explicit so a successful green GitHub build is not mistaken for a completed or tested banking mod. The next code milestone is to implement and test a replacement BankScreen against the original BankMenu and BankActionPacket API, then add the new shared ATM account system. The existing Personal Bank block's behavior is out of scope and should remain untouched.

## What the finished rework is intended to do

- Repair the existing Minecraft Money interfaces, starting with the bank screen shown in the supplied screenshot.
- Make amount entry, Deposit, Deposit All, Withdraw, and Withdraw All readable and verifiably functional.
- Preserve the existing wallet/coin system.
- Leave the old Personal Bank block's behavior alone.
- Add a separate ATM block with one persistent player account accessible from every ATM.
- Add transaction history and clear success/error feedback.
- Pay **0.5% interest per real-world 24-hour period**, compounded daily, with no balance cap; accrue while players are offline; credit the bank account, never the wallet.

## Build on GitHub (browser only)

1. Create a new GitHub repository, for example `MinecraftMoney-Rework`.
2. Upload the contents of this project folder to the repository root. Make sure `.github/workflows/build.yml` is included.
3. Commit the files to the `main` branch.
4. Open the repository's **Actions** tab.
5. Select **Build Minecraft Money Rework**.
6. Click **Run workflow** and confirm.
7. When the run turns green, open it and download the `MinecraftMoney-Rework-JAR` artifact.

The workflow uses Temurin Java 25 and Gradle 9.2.1. No local Java or Gradle installation is needed on your computer.

## Current API facts inspected from the supplied 1.1.0 JAR

- `com.artof.minecraftmoney.data.PlayerCurrencyData` exposes `getCurrency(Player)`, `setCurrency(Player,long)`, `addCurrency(Player,long)`, `removeCurrency(Player,long)`, and `hasCurrency(Player,long)`.
- `com.artof.minecraftmoney.menu.BankMenu` exposes `getBlockEntity()`.
- `com.artof.minecraftmoney.block.entity.BankBlockEntity` exposes `getBalance(Player)`, `setBalance(Player,long)`, `deposit(Player,long)`, and `withdraw(Player,long)`.
- `com.artof.minecraftmoney.network.BankActionPacket` carries a block position, deposit/withdraw flag, and amount.
- Existing screen classes are present in the JAR, including `BankScreen`, `PortableBankScreen`, `ShopScreen`, `PersonalSellerScreen`, `PortableShopScreen`, and `ExperienceScreen`.

These signatures were read from the uploaded binary using `javap`; they are not a substitute for testing transaction behavior in a running client/server.

## Files

- `libs/minecraftmoney-1.1.0.jar` — supplied original dependency/API reference.
- `src/main/java/.../MoneyRework.java` — mod entry point.
- `.github/workflows/build.yml` — cloud build workflow.
- `build.gradle`, `settings.gradle`, `gradle.properties` — NeoForge build configuration.
