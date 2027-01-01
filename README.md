# ERYDON

![Animated ERYDON logo](docs/branding/erydon-logo.gif)

ERYDON is a Fabric mod for Minecraft 1.21.1 focused on detailed architectural
building. It provides decorative stone and marble families, connected textures,
custom slopes and structural pieces, lighting, and classical through modern
design details.

This repository contains the standard ERYDON mod source and the runtime assets
required to build its JAR. It does not contain old Git history, development
worlds, local runtime state, or the separately distributed ERYDON Collection
32x/64x pack ZIPs.

## Changes in 2.1.9

- The [optional frame recorder](docs/frame-recorder.md) now builds separately
  for Fabric 1.21.1 and reports active resource packs and debug HUD changes.
- Use the compat3 Collection packs with the new Synapheia rule folders and
  [compiled stone surfaces](docs/SURFACE_MESHES.md) introduced in 2.1.8.

## Changes in 2.1.7

- On Sodium 0.6.13, keep edits made while a chunk section is being built or
  sorted. This lets both halves of an arch redraw even when the camera stays still.
- Build slope and coping shapes with fewer intermediate steps. The block
  states, saved properties and ordered collision boxes are unchanged.
- Reuse model identifiers and prepare multipart conditions once per block
  load for supported built-in definitions. Resource pack overrides keep
  their usual loading path.

## Supported platform

- Minecraft `1.21.1`
- Fabric Loader `0.19.3` or newer compatible 1.21.1 release
- Fabric API `0.116.12+1.21.1` or newer compatible 1.21.1 release
- Java 21
- Family compatibility generation `3` (`compat3`)

ERYDON uses its built-in Synapheia engine for repeat and connected-overlay
textures. Continuity is neither required nor bundled.

Pack authors should put ERYDON rules in `assets/minecraft/synapheia/erydon/`.
Use the matching Collection packs for high-resolution overrides. Older OptiFine
and MCPatcher rule files are ignored by Synapheia. Keep existing texture paths.
See [migrating a pack](docs/synapheia/ARCHITECTURE.md#migrating-a-pack).

## Upgrading a world

Back up the original world and the mods folder before upgrading. Test a copy with
the 1.21.1 versions of every mod that supplied blocks or items. Keep the original
save for 1.20.1. Minecraft upgrades its save format when it writes the copy.

Use Sodium 0.6.13 for the optional Sodium rendering path. Fabric's renderer API
is integrated into this Sodium version. Remove Indium when switching to this
combination. The reference versions for Iris and Continuity are 1.8.8 and 3.0.0.

## Installation

1. Install Minecraft 1.21.1 and Fabric Loader.
2. Install Fabric API.
3. Copy the ERYDON JAR into the instance's `mods` folder.
4. Optional rendering, recipe-viewer, Mod Menu, EMI, and Axiom integrations are
   enabled when their compatible mods are installed.

Official Collection resource packs are distributed separately so this source
repository remains a practical size. Use only releases published by ERYDON's
official project pages.

IntelliJ's development client includes REI for testing Creative/recipe searches.
Reload the Gradle project after dependency changes, then restart the client.

## Touring the block showcases

With operator permission, stand just northwest of a clear area and run one
of these commands. The entrances face north.

| Command | Build | Width × height × depth |
| --- | --- | --- |
| `/erydon showcase blocktypes georgian` | A pavilion with a balustraded court, nine labelled features and two coffered ceiling finishes | 29 × 12 × 21 |
| `/erydon showcase blocktypes gothic` | A hall with pointed arches, traceried windows and six labelled features including the Gothic Ornate Surround | 21 × 17 × 25 |

The floor starts one block east and south of your feet at the same height.
Check the coordinates and replacement count in chat. **Confirming clears the
entire box**, including the space between displays. Click the green suggestion
to fill in the command with its two-digit code and send it within five minutes.
Preparing another showcase replaces the pending choice.

For the separate material comparison grid, use `/erydon showcase texture`.

## Recalculating connected blocks

Operators can use `/recalc list` to choose a cluster type. Click a name to fill
in the command, then press Tab to choose an area. If the server has disabled
the shortcut, use `/erydon recalc` with the same options.

| Command | What it selects |
| --- | --- |
| `/recalc columns chunk` | Columns in the current chunk at any height |
| `/recalc windows box ~ ~ ~ ~9 ~5 ~9` | Windows in a 10 × 6 × 10 box starting at your feet |
| `/recalc arches radius 12` | Arches up to 12 blocks away on each axis |
| `/recalc walls here` | Georgian Walls within the server's default radius |

Both box corners count and either can come first. Each side can span up to
twice the server's maximum radius plus one block (65 blocks by default).
Touching one member selects its whole connected cluster, even across a box
or chunk boundary. Manual locks and safety limits still apply.

Omit the area to use the default radius or omit the type to include every
supported cluster. Use `/recalc cancel` to stop a queued or running scan.

## Build prerequisites

- A 64-bit JDK 21
- Python 3.13 or newer
- Internet access for Gradle's declared build dependencies

On Windows PowerShell:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
python -m pip install -r requirements.txt
.\gradlew.bat build
```

On Linux or macOS:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install --upgrade pip
python -m pip install -r requirements.txt
./gradlew build
```

Use `build` for everyday work. It reuses passing checks whose inputs still
match. Use `clean build` for a from-scratch build, as CI does.

The release-shaped output is written to:

`build/libs/erydon-fabric-mc1.21.1-compat3-2.1.9.jar`

The standard `build` task runs compilation, tests, source audits, texture-alias
validation, restored-family fixture checks, and the final JAR audit. For the
additional read-only model safety suite, run:

```text
./gradlew auditErydonModelGeometrySafety
```

See `docs/VALIDATION.md` for the public and internal validation boundary.

## Project status and support

This branch targets Fabric/Minecraft 1.21.1. Bugs and public source questions
belong in <https://github.com/erydon-mod/erydon-fabric-mc1.21.1/issues>. Security reports should
follow `SECURITY.md`.

## Licences

ERYDON's current primary licence is Oliver's Minecraft Mods Restricted License
1.0 (`LicenseRef-Oliver-Restricted-1.0`), the same as the other Collection
products. Public source access does not make it open-source; see [LICENSE](LICENSE).

Earlier MIT code and CC BY-SA 4.0 asset grants remain intact for material
already supplied under those terms. See [PRIOR-LICENSING.md](PRIOR-LICENSING.md),
[LICENSE-CODE.md](LICENSE-CODE.md) and [LICENSE-ASSETS.md](LICENSE-ASSETS.md).
Fonts, the Gradle wrapper and explicitly licensed helpers retain their own
terms in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
