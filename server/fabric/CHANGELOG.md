# Changelog

## 0.1.0-alpha.12

- Stream target block hits through `block.target_hit` with the vanilla hit
  strength (1–15), previous redstone power, target coordinates, and optional
  firing player. Each hit reports its own score during an existing power pulse.
- Stream projectile collisions with blocks through `block.projectile_hit`,
  including the block, exact hit position, hit face, projectile type and UUID,
  dimension, and optional player owner.
- Python SDK `0.1.0a12` adds typed event models and event constants for both
  events, supporting `watch_event()` and `subscribe_event()`.

## 0.1.0-alpha.11

- Rename the player position endpoint to `GET /v1/players/{username}/location`.
  Python SDK `0.1.0a11` exposes `get_player_location()` and `Player.get_location()`
  and uses `Vec3` for precise coordinates and `BlockPos` for block coordinates.
- Bind Python players received in events to the client that opened the stream,
  and add typed event name constants for subscriptions.
- Add `fill()` modes `replace`, `destroy`, `keep`, `outline`, `hollow`, and
  `strict`, plus optional filters for existing block IDs and properties.
- Build and test the mod against the dedicated Minecraft server JAR.

## 0.1.0-alpha.10

- Return every destination slot and its added count from `give_item()`, with a
  representative hotbar slot for the `give → select → use` lesson flow
- Select hotbar slots 0–8 through REST and Python SDK `0.1.0a10`, synchronizing
  the player's client and cancelling mining or main-hand item use on changes
- Document split stacks, offhand insertion, and overflow; add a runnable bone-meal
  example and verify wheat growth through the complete give/select/use flow

## 0.1.0-alpha.9

- Add client-bound Python `Player` methods for block targeting, block and entity
  attacks, and continuous mining, with native reach, protection callbacks, drops,
  durability, and arm-swing and crack animations
- Use the main-hand item on blocks, entities, or in the air, and support continuous
  item use with explicit release for charged weapons and other held-use items
- Give connected players items through REST and Python using vanilla stacking and
  overflow rules; add 1,658 Minecraft 26.3 `items` constants to Python SDK `0.1.0a9`
- Read and write block-state properties, returning complete immutable block
  snapshots; retain `GetBlockResult` as an alias for `Block`
- Return `None` from Python `get_player()` when the player is disconnected
- Close the HTTP server when a dedicated Minecraft server stops
- Expand headless Fabric GameTests for native player interactions and inventory
  operations

## 0.1.0-alpha.8

- Stream player arm swings, block attacks, block use, and item use through REST
  and Python SDK `0.1.0a8`, including typed event streams and background callbacks
- Change a connected player's game mode between creative and survival through
  REST and Python
- Enable commands in the Compose examples and use normal difficulty so hostile
  mobs can be summoned

## 0.1.0-alpha.7

- Receive typed Python event callbacks in the background with `subscribe_event()`
  in SDK `0.1.0a7`, with explicit readiness, cooperative shutdown, and error
  propagation

## 0.1.0-alpha.6

- Ship the versioned vanilla registry snapshot used by Python SDK `0.1.0a6` for
  `blocks` and `entities` constants with editor completion
- Add a development-only registry exporter and verify the snapshot against
  Minecraft 26.3 during builds; keep generation tooling outside the mod JAR

## 0.1.0-alpha.5

- Stream confirmed player deaths with the death message and location, and consume
  chat and death events through the Python SDK's generic `watch_event()` API
- Ship Python type information with `py.typed` and narrow event types based on
  the selected filter
- List loaded entities through REST and the Python SDK, with type and sphere
  filters, distance sorting, and a result limit; return position, rotation, name,
  and health

## 0.1.0-alpha.4

- REST と Python SDK から UUID 指定、または種類と任意の球形範囲指定でエンティティを kill できる。
- ワールド時刻の取得・設定・加算と、組み込み・カスタムの時刻マーカーへの移動に対応する。

## 0.1.0-alpha.3

- Support Minecraft Java Edition 26.3 with updated Fabric dependencies

## 0.1.0-alpha.2

- Fill an inclusive region containing up to 32,768 blocks
- Read the block ID at one position in a loaded dimension
- Stream player chat messages through a resumable Server-Sent Events API
- Teleport connected players to absolute coordinates with optional dimension and rotation

## 0.1.0-alpha.1

Initial public alpha release.

- Broadcast a system message to connected players
- List connected players
- Read a connected player's position and look direction
- Set one block in a loaded dimension
- Summon one entity with optional NBT in a loaded dimension
- Support Fabric dedicated servers and integrated singleplayer servers
- Configure the listener through `config/boxloom.json` or environment variables
- Allow unauthenticated loopback use and optional Bearer authentication
