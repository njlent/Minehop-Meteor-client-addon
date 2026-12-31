# 26.4.1 update log

Target:

- Minecraft 26.4.1
- Meteor Client 26.4.1-SNAPSHOT
- Fabric Loader 0.20.1
- Fabric API 0.170.1+26.4.1
- Loom 1.20-SNAPSHOT
- Gradle 9.9.4
- JDK 25

Sources checked:

- Meteor Client `master` commit [`d55aa7ab`](https://github.com/MeteorDevelopment/meteor-client/commit/d55aa7ab3a5f44d4d2d150abc4af78d5ae8ffda7) uses this Minecraft, Loader, Loom, Gradle, and JDK stack.
- The published Meteor dependency for this target is `meteordevelopment:meteor-client:26.4.1-SNAPSHOT`.
- Decompiled 26.2 and 26.4.1 `Entity`, `LivingEntity`, `Player`, `LocalPlayer`, and `ServerGamePacketListenerImpl`, compared method by method.

Source port:

- Moved the player speed-check mixins from `handleMovePlayer` to `handlePlayerPositionChange`, where 26.4.1 keeps the `100.0f` and `300.0f` limits. The old target still compiles, but crashes the game at startup.
- Kept the movement formulas, defaults, jump behavior, speed cap, crouch-height adjustment, and collision toggle unchanged.

Vanilla changes that need no port:

- `Player.canSimulateMovement` is replaced by `getMoveSimulationType`, with the same result for players.
- Fall damage moved out of `Entity.move`. The server still calculates it from the player's movement packets.
- `Mth.sin` and `Mth.cos` now round to the nearest table entry instead of truncating. Turning gives slightly different positions than on 26.2, with and without the module.

Verification:

- `./gradlew clean build --stacktrace --warning-mode all` passes without warnings with Gradle 9.9.4 and the JDK 25 toolchain.
- The build produces `release/minehop-meteor-1.2.24+26.4.1.jar` and `release/minehop-meteor-latest.jar`.
- All mixins apply in a running 26.4.1 client with Meteor Client.
- The same scripted movement was recorded tick by tick in singleplayer on 26.2 (v1.2.23) and 26.4.1, with the module on and off: walking, bunnyhopping, air strafing, crouching, ice, ladders, water, slow falling, levitation, fall damage, creative flight, and custom settings.
  - Without turning, the positions are identical.
  - With turning, they differ by less than 0.001 blocks. With the 26.2 sine formula put back for the test, the difference drops to less than 1e-15 blocks.
- The collision toggle and player sizes match 26.2. The server accepts moves of 15 and 40 blocks in one tick, on foot and in a boat, with its movement checks enabled for the singleplayer owner.
- Not tested: multiplayer servers, and gliding with an elytra.

Follow-up: hitboxes and multiplayer

- The crouch height adjustment replaced the size of every living entity, also with the module off. It now only changes the crouching pose of your own player while Bunnyhopping is on. Everything else keeps its vanilla size: swimming, crawling and gliding players, baby mobs, slimes, and other players.
- On servers you don't host, crouching keeps the vanilla height of 1.5 blocks. With 1.35 blocks, unmodified servers pulled the player back at low ceilings.
- Hosting a world no longer applies Minehop's movement to guests, and the module no longer changes how mobs jump.
- Singleplayer movement was recorded again and is identical to the version before this change, apart from the vanilla crouch height with the module or the option off.
- Tested as a guest in a world hosted by a second client without Minehop or Meteor, with that server's movement checks active:
  - No pull-backs while bunnyhopping, strafing, crouching, crawling, swimming, gliding, or jumping under low ceilings. Before, the player was pulled back at low ceilings and got stuck in 1 block gaps.
  - Random jumping and sneaking between low ceilings gave 2 pull-backs in 3600 ticks with the module on, and none in 3150 ticks with it off. In the traced case, the server had stood the player up one tick before the client did.
- Not tested: dedicated servers, Paper, anti-cheat plugins, and guests in a world hosted with Minehop.
