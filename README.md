# LowEnd Optimizer

Lightweight Fabric client mod for Minecraft 1.21.1, aimed at low-end 4GB phones.

- Low-spec video preset on launch (toggleable)
- Particle + entity distance culling
- Memory guard (GC request when heap is nearly full)
- In-game options screen: press **O** (rebind in Controls)

Config: `config/lowend-optimizer.properties`

## Build

Local (JDK 21 + Gradle): `gradle build` -> `build/libs/lowend-optimizer-<version>.jar`

CI: every push builds and uploads the jar as an Actions artifact. Push a tag like `v0.2.0` to publish a GitHub Release.
