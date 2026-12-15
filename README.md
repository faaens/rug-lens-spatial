# Rug Lens Spatial

A port of the Rug Lens Android app (Solana token risk check) to PICO OS 6 as a spatial panel app, built for the PICO Space Program with Claude Code and `@picoxr/pico-cli`. Kotlin, PICO Spatial SDK 6.3.4. Runs in the PICO OS 6 Emulator; no headset needed.

Original app: https://github.com/fogvale/rug-lens.

**What works now**

- A check window: paste a Solana token link or address and press **Check**. The app finds the address and says whether it is a token mint, a liquidity pool or an address whose type is resolved on check, with the Solscan explorer link.
- Supported inputs: bare addresses, `solana:` pay links, and pump.fun, GeckoTerminal, DEX Screener, Birdeye, Jupiter and Solscan links. Referral and query parameters are ignored. The parser is ported from Rug Lens with unit tests (`./gradlew testDebugUnitTest`, also run before every push).
- Sample buttons fill in example inputs so the check can be tried in the emulator without typing.

**Planned:** the on-chain risk checks from Rug Lens (mint and freeze authority, holder concentration, liquidity) shown as spatial panels.

## Build

Requirements: JDK 21, Android SDK 35, Node 20+ and `npm install -g @picoxr/pico-cli`.

```shell
pico-cli setup --agent-tool claude-code --region row --yes
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. CI builds it by hand or on a release tag (see Actions artifacts). Unit tests run locally before every push through `.githooks/pre-push`; enable it once with `git config core.hooksPath .githooks`.

## Run in the emulator

```shell
pico-cli emulator install
pico-cli emulator start
pico-cli app install app/build/outputs/apk/debug/app-debug.apk
pico-cli app launch com.fogvale.ruglensspatial
```

## Test steps

1. Start the emulator and install the APK as above.
2. Launch Rug Lens Spatial from the app library. The check window opens.
3. Press **Jupiter link**: the result shows "Token mint" and the JUP mint address.
4. Press **Not an address**: the result says no Solana address was found.
5. Paste any token link into the field and press **Check**.

## AI agents used

Claude Code (Claude Opus 5.5) with the PICO Spatial agentic tools plugin installed by `pico-cli setup`.

## License

Apache 2.0, see [LICENSE](LICENSE).
