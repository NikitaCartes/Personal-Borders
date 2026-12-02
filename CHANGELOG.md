### 1.2.0
##### Minecraft 1.21.x, 26.1-26.4,  Fabric & NeoForge

1) Fail-closed border parsing: invalid or out-of-range contexts fall back per key to the default border with a warn
2) Remove Nether center scaling: clients see the border at the exact `center.x/z` and distances from LuckPerms in every dimension, with no coordinate scaling
3) Without a default node and a dimension node, the Nether and the End use their own vanilla border instead of the overworld border

### 1.1.0
##### Minecraft 1.21.x, 26.1-26.3,  Fabric & NeoForge

1) Migrate to a Stonecutter multiloader project on a single Mojang-mapped source tree
2) Add NeoForge support
3) Support Minecraft 26.1–26.3
4) Fix server-thread stalls: async LuckPerms loads with 5s throttle instead of blocking join, concurrent border map
5) Forward vanilla `/worldborder` changes to players without a personal border
6) Re-send personal border after dimension travel
7) Clamp End-portal respawn against the overworld border
8) Seed only missing LuckPerms template nodes

### 1.0.0
##### Minecraft 1.21.1-1.21.10

1) Add icon for mod
2) Clean logs

### 0.6.0
##### Minecraft 1.21.1

1) Add restriction for mobs
2) Fix spawn location for players

### 0.5.0
##### Minecraft 1.21.1

1) Just mixin in every call of `getWorldBorder`

### 0.4.0
##### Minecraft 1.21.1

1) Apply border only if permission node is enabled

### 0.3.0
##### Minecraft 1.21.1

1) Update border when player LuckPerms group changes

### 0.2.0
##### Minecraft 1.21.1

1) Send world border only when it needed
2) Fix few errors with world border calculation
3) Add suggestion for luckperms
4) Change from `radius` to `distance` in luckperms context

### 0.1.0
##### Minecraft 1.21.1

1) First commit with support for LuckPerms and updating border every tick