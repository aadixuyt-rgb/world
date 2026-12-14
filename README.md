# WorldFX — Minecraft 1.21.4 (Fabric)

A client-only standalone recreation of the **World** and **Particles** visual feature groups from BKClient Full 3.1.4. It has a separate settings GUI and stores its configuration in one file under `.minecraft/config`.

## Included features

### World
- Classic ambient floating stars/particles.
- Shooting Stars mode.
- Fireflies mode (added in this correction after checking the uploaded 3.1.4 JAR).
- Theme or custom RGB color.
- Cube/Round star style.
- Star count, speed, length and size.
- Lighting/glow toggle, radius and strength controls.

### Particles
- Particles on attack.
- Totem-pop particles.
- Projectile trails for arrows, tridents and ender pearls.
- Ambient world particles.
- Particles on player movement.
- Particle types: Client, Circle, Bloom, Star, Heart, Snow, Dollar and Pumpkin.
- Size, Glow, Glow Strength and Rotation.

## GUI

Press **Right Shift** to open the two-tab WorldFX menu. Click a toggle to turn it on/off, click a choice to cycle its options, and drag/click a slider to change its value. Changes are saved automatically to:

`.minecraft/config/worldfx.properties`

## Privacy / local behavior

This project contains no update checker, telemetry, Discord integration, remote API, HTTP client, socket client or remote configuration. Its only persistent write is `config/worldfx.properties`. The attack and totem hooks only create local visual particles; they do not send packets. Normal Minecraft multiplayer traffic is unchanged.

## Build

Requirements: Java 21, Gradle 8.12 (or a compatible Gradle 8.x release), and internet access on the first build so Gradle can fetch Minecraft/Fabric dependencies.

```bash
gradle build
```

The mod JAR is created in `build/libs/WorldFX-1.0.1.jar`. Put that JAR in the `mods` folder of a Fabric 1.21.4 instance with Fabric API installed.

## Source basis and version note

The uploaded reference JAR is BK Client Full 3.1.4 for Minecraft 1.21.4. Its class metadata was inspected locally: `World` exposes Classic, Shooting Stars and Fireflies; `Particles$ParticleType` exposes heart, star, glow, circle, client, snowflake, dollar and pumpkin textures. This project is a clean standalone recreation of those visual feature groups, not a byte-for-byte extraction or a guarantee of pixel-identical behavior. It excludes the rest of BK Client.

The feature names, setting concepts, selected modes, particle type names and World slider defaults were checked against the uploaded 3.1.4 JAR's compiled class metadata (`World`, `Particles`, and `Particles$ParticleType`).

The particle images in this project are newly generated simple icons, not copied from BKClient.

## Current limitations

- The World lighting controls create a local visual halo around the stars/particles; they do not modify Minecraft's actual block-light map.
- The World and Particles behavior is a standalone recreation, so timing and visual details can differ from BKClient.
- Build verification is still pending: Java 21 is available here, but Gradle is not installed in this environment. Do not treat this source archive as a tested release until `gradle build` succeeds and the mod is tested in a separate Fabric 1.21.4 profile.
