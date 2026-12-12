# ASTRA CLIENT

A modular Minecraft client and desktop launcher designed for independently maintained Minecraft-version adapters.

> **Development status:** launcher UI preview. The version selector and local preferences work, but Minecraft authentication, installation, launching, and in-game adapters are not implemented yet.

## Current launcher preview

The current visual refresh is marked **REDESIGN 2.0 / BUILD 17** in the launcher window. The desktop launcher currently includes:

- Dark navy interface with blue/cyan accents.
- Navigation for Play, Versions, and Settings.
- All 14 requested Minecraft version targets shown in the selector.
- A version list that clearly marks every target as **planned**.
- Locally saved selected version, RAM preference, and graphics profile.
- A Windows/Linux distribution ZIP produced by GitHub Actions.

The Launch Minecraft button is currently informational. It does not start the game yet.

## Minecraft version targets

The target list is maintained in config/versions.json. Every target remains **planned** until its adapter is implemented, built, launched, and tested.

## Build the launcher

GitHub Actions builds the project automatically on pushes to main.

To download the launcher preview:
1. Open the repository's Actions tab.
2. Open the latest successful ASTRA CLIENT CI run.
3. Find Artifacts at the bottom of the run page.
4. Download ASTRA-CLIENT-REDESIGN-B17.
5. Extract the ZIP and run the launcher script from its bin folder. The launcher is compiled for Java 8 compatibility and should run with the Java 8 runtime already installed on older Windows setups.

For a local Gradle build, run: gradle clean build :launcher:distZip

## Repository layout

    ASTRA-CLIENT/
    ├── launcher/                 # Swing desktop launcher
    ├── common/                   # Minecraft-independent shared code
    ├── versions/                 # Future version-specific adapters
    ├── compatibility/            # Future compatibility contracts
    ├── modules/                  # Future shared in-game modules
    ├── config/                   # Version registry and launcher defaults
    ├── scripts/                  # Repository validation scripts
    └── .github/workflows/        # CI builds and artifacts

## Development principles

1. Keep Minecraft-mapped code inside the relevant version adapter.
2. Keep Minecraft and loader dependencies inside the relevant adapter.
3. Use the Java runtime/toolchain required by each Minecraft target.
4. Never mark a version stable only because its metadata exists.
5. Compile and test every implemented adapter independently.

## Next milestones

1. Microsoft account authentication.
2. Minecraft asset, library, and version installation.
3. Safe game launch with version-specific Java runtime selection.
4. First in-game adapter, then the remaining version targets.
