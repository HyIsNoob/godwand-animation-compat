# God Wand: Animation & Camera Compat

Cast God Wand spells with your favorite combat, camera, and player model mods. Fuga keeps its two-hand wind-up before you draw the bow, and God Wand takes over the camera for its cutscenes.

## Install

1. Pick the addon JAR for **Forge 1.20.1**, **NeoForge 1.21.1**, or **NeoForge 26.3**.
2. Put it in your `mods` folder with **God Wand 1.8.1 or newer** for the same Minecraft version and loader. [Get God Wand](https://www.curseforge.com/minecraft/mc-mods/god-wand/files/all)
3. Add the compatible mods you want to play with, along with any requirements listed on their download pages.

For multiplayer with Epic Fight, the server also needs this addon to give the wand its Epic Fight fighting style.

## What works together

| Optional mod | What changes in-game | Minecraft versions |
| --- | --- | --- |
| [Epic Fight](https://modrinth.com/mod/epic-fight) | The wand has a spear-style stance and spell animations in Battle Mode. The cutscene takes over the view and pauses Epic Fight's lock-on. | 1.20.1, 1.21.1 |
| [Better Combat](https://modrinth.com/mod/better-combat) | The wand keeps its regular swings between spells. God Wand handles left click for Blue and Block Dominion. | All three |
| [playerAnimator](https://modrinth.com/mod/playeranimator) | Adds wand poses for spells like Fuga, Atomic, and Block Dominion. | 1.20.1, 1.21.1 |
| [Player Animation Library](https://modrinth.com/mod/player-animation-library) | Adds wand poses for spells like Fuga, Atomic, and Block Dominion. Better Combat on 26.3 also needs this library. | 26.3 |
| [Yes Steve Model](https://modrinth.com/mod/yes-steve-model) | **Default** and custom models with the same rig animate automatically for spells and wing flight. Other rigs can use their own God Wand animations. | 1.20.1, 1.21.1 |
| [Better Third Person](https://modrinth.com/mod/better-third-person) | Aim the wand where your third-person crosshair points, then let God Wand control the cutscene. | 1.20.1, 1.21.1 |
| [Shoulder Surfing Reloaded](https://modrinth.com/mod/shoulder-surfing-reloaded) | Aim over the shoulder and let God Wand control the cutscene. | All three |
| [First-person Model](https://modrinth.com/mod/first-person-model) | Hides your first-person body for scenes where it would block the view. | All three |

Choose either Better Third Person or Shoulder Surfing Reloaded 5.3.1. That version of Shoulder Surfing marks the two mods as incompatible.

## Settings

Minecraft creates `config/godwand_anim_compat-client.properties` after the first launch. Each integration starts enabled. Set its entry to `false` and restart the game to turn it off. `bettercombat=false` turns off the Better Combat integration. For the bundled cast poses, use `playeranimator=false` on 1.20.1 and 1.21.1, or `player_animation_library=false` on 26.3.

For updates, see the [changelog](CHANGELOG.md).

<details>
<summary>For Yes Steve Model creators</summary>

On 1.20.1 and 1.21.1, the addon exposes the current spell pose as `v.godwand_cast_pose` in Yes Steve Model 2.6.5. **Default** and custom models with matching body joints and held-item anchors get the built-in spell poses automatically. A different rig can bind its own animations to the values below. For Fuga, use `17` for the opening hand pose, blend into `5` after charge tick 144 as the arrow forms, and use `6` when it fires. Return to your normal animation graph on `0`. For the local player, inspect the value with `/ysmclient molang execute v.godwand_cast_pose`.

| Value | Pose | Value | Pose |
| --- | --- | --- | --- |
| 0 | None | 9 | Sword Rain build |
| 1 | Holding wand | 10 | Sword Rain command |
| 2 | Generic charge | 11 | Blue hold |
| 3 | Atomic charge | 12 | Red charge |
| 4 | Atomic release | 13 | Purple shot |
| 5 | Fuga draw | 14 | Block Dominion idle |
| 6 | Fuga fire | 15 | Block Dominion volley |
| 7 | Silent Gate build | 16 | Block Dominion flying |
| 8 | Silent Gate command | 17 | Fuga opening hand ritual |

</details>

<details>
<summary>Build from source</summary>

Use JDK 17, 21, and 25 toolchains. The build locates the three God Wand 1.8.1 JARs in `libs/`, the directory set by `-PgodWandDir=...`, or the local God Wand release directory already configured in Gradle.

```powershell
.\gradlew.bat test build --no-daemon --max-workers=1 --console=plain
```

The full build copies the upload-ready JARs into `release/<version>/` at the repository root. To build and collect them directly, run `./gradlew collectReleaseJars` (`.\gradlew.bat collectReleaseJars` on Windows).

</details>

## License

This addon is released under the [MIT License](LICENSE).
