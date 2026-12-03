# ValkyriaRTP

Safe async wilderness random teleport for the Mira ecosystem.

## Downloads and compatibility

| Server target | Java | Final JAR name | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | `MiraRTP_1.18.2.jar` | [Download 1.18.2 JAR](https://github.com/FiveSOCE/Valkyria-RTP/releases/download/dev-1.18.2/MiraRTP_1.18.2.jar) |
| **Paper 1.21.11–26.3** | Java 21 baseline; Paper 26.3 requires Java 25 | `ValkyriaRTP_1.21.11-26.3.jar` | [Download modern JAR](https://github.com/FiveSOCE/Valkyria-RTP/releases/download/valkyria-modern-1.21.11-26.3/ValkyriaRTP_1.21.11-26.3.jar) |

**Build status:** Modern build passed ([CI run 46872175369](https://github.com/FiveSOCE/Valkyria-RTP/actions/runs/46872175369)), source `8a572fccdf5fa16723dc8ff3183d376dba793829`. Published JAR SHA-256: `bbb43e7721f762df495c90e1a29682c2f81766a1c190924edc4a790047f07ab4`. In-game testing remains outstanding.

**Installation:** Back up plugin data, remove older JAR copies and install only the build matching your server. Never install both builds together.

[Legacy source](https://github.com/FiveSOCE/Valkyria-RTP/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Valkyria-RTP) · [All releases](https://github.com/FiveSOCE/Valkyria-RTP/releases)

## Dependencies and installation

- Paper 1.21.11
- Java 21
- MiraCore 0.2.0 or newer
- MiraFactions 0.2.8 or newer
- Multiverse-Core optional when the configured target world is managed by Multiverse
- MiraCosmetics optional/recommended for centralized teleport effects

ValkyriaRTP deliberately contains no combat-tag logic. CombatTag remains a separate future plugin.

## Search and Safety

A request picks random X/Z candidates in an area-uniform ring between the configured minimum and maximum radius. v0.1.1 resolves that ring around the world-border center by default instead of hardcoding world coordinate 0,0. The center can also be set to world spawn or custom coordinates.

Candidate chunks load asynchronously. The final landing position must have:

- solid ground
- passable feet/head space
- no liquid in the player space
- no configured hazardous material
- no dangerous tree-top landing when enabled
- an allowed world-border position
- no faction claim, SafeZone or WarZone under the default policy

The default hazard list includes bedrock, fire, soul fire, campfires, berry bushes, wither roses, pointed dripstone and portal blocks in addition to the existing water/lava/cactus/powder-snow/magma/leaves checks.

## Request Concurrency and Cooldowns

Only one RTP search may run for a player at a time. Repeated `/rtp` commands while an asynchronous search is already active are rejected, preventing competing successful teleports.

Cooldowns use MiraCore's shared `CooldownService` and start only after a successful teleport. `/rtp status` shows whether a search is active or how much cooldown remains.

## Cosmetics

ValkyriaRTP does not create its own teleport particles. MiraCosmetics v0.1.1 listens to successful Paper player teleport events globally, so an RTP teleport automatically uses the player's configured TELEPORT cosmetic without duplicated visual logic.

## Commands

| Command | Permission | What it does |
| --- | --- | --- |
| `/rtp` | `mirartp.use` | Starts one safe wilderness search. |
| `/rtp status` | `mirartp.use` | Shows active-search/cooldown state. |
| `/rtp reload` | `mirartp.admin` | Reloads the RTP configuration and safety material set. |

## API / Events

`RtpApi` is registered through Bukkit ServicesManager and MiraCore. It exposes programmatic requests, active-search state and remaining cooldown.

A typed `RtpTeleportEvent` fires after a successful random teleport.

Successful teleports can be recorded in MiraCore audit history, including destination coordinates and the number of search attempts.

## Configuration

`config.yml` controls the target world, center/radius, attempt count, cooldown, hazard policy, Factions territory policy, world-border padding and successful-teleport auditing.


## Permissions

| Permission | Default | Description |
| --- | --- | --- |
| `mirartp.use` | true | Allows use of /rtp. |
| `mirartp.bypass.cooldown` | op | Bypasses the RTP cooldown. |
| `mirartp.admin` | op | Allows /rtp reload. |

## Migration compatibility

Legacy Java API and event classes, permission nodes, configuration, safe location checks and faction territory restrictions remain supported. Existing files are copied without overwriting destination files. Back up both directories and never install both JARs. Verify teleport behavior on staging.
