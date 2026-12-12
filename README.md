# ASTRA CLIENT

A modular Minecraft client and launcher designed for independently maintained Minecraft-version adapters.

> **Development status:** architecture scaffold. No Minecraft version is marked stable or supported until its adapter builds, launches, and passes its compatibility checks.

## Project goals

- Version-aware launcher and selector.
- Shared client functionality separated from Minecraft-specific code.
- Independent adapters and dependency sets for each Minecraft version.
- Automated validation and per-version build jobs.
- Honest compatibility status: planned, experimental, or stable only after testing.

## Supported version targets

The initial target list is maintained in [`config/versions.json`](config/versions.json). At this stage every target is **planned**; this repository does not yet claim working in-game support.

## Repository layout

```text
ASTRA-CLIENT/
├── launcher/                 # Launcher application (future implementation)
├── common/                   # Minecraft-independent shared code
├── versions/                 # Version-specific adapters
├── compatibility/            # Compatibility contracts and helpers
├── modules/                  # Shared client modules
├── config/                   # Version registry and launcher defaults
├── scripts/                  # Repository validation scripts
└── .github/workflows/        # CI checks
```

## Development principles

1. Never share Minecraft-mapped code across versions unless the API is genuinely compatible.
2. Keep Minecraft and loader dependencies inside the relevant adapter.
3. Use the Java runtime/toolchain required by each Minecraft target.
4. A version is not **stable** merely because its metadata exists.
5. CI must compile and test each implemented adapter independently.

## Current milestone

This first commit establishes the project structure, version registry, and automated metadata validation. The launcher, Fabric adapters, and in-game modules will be added in later milestones.

## Contributing

When adding a version:
1. Add its metadata to `config/versions.json`.
2. Create its adapter under `versions/`.
3. Declare exact Minecraft, loader, mappings, and API dependencies.
4. Add a dedicated CI build/test job.
5. Keep its status as `planned` or `experimental` until tests pass.
