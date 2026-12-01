# God Wand: Animation & Camera Compat

Cast God Wand spells with your favorite combat, camera, and player model mods. Fuga keeps its two-hand wind-up before you draw the bow, and God Wand takes over the camera for its cutscenes.

## Install

1. Pick the addon JAR for **Forge 1.20.1** or **NeoForge 1.21.1**.
2. Put it in your `mods` folder with **God Wand 1.8.1 or newer** for the same Minecraft version and loader. [Get God Wand](https://www.curseforge.com/minecraft/mc-mods/god-wand/files/all)
3. Add the compatible mods you want to play with, along with any requirements listed on their download pages.

For multiplayer with Epic Fight, the server also needs this addon to give the wand its Epic Fight fighting style.

## What works together

| Optional mod | What changes in-game |
| --- | --- |
| [Epic Fight](https://modrinth.com/mod/epic-fight) | The wand has a spear-style stance and spell animations in Battle Mode. The cutscene takes over the view and pauses Epic Fight's lock-on. |
| [Better Combat](https://modrinth.com/mod/better-combat) | The wand keeps its regular swings between spells. God Wand handles left click for Blue and Block Dominion. |
| [playerAnimator](https://modrinth.com/mod/playeranimator) | Adds wand poses for spells like Fuga, Atomic, and Block Dominion. |
| [Yes Steve Model](https://modrinth.com/mod/yes-steve-model) | Your chosen model stays active while casting. Models with God Wand animations can show their own poses for spells and wing flight. |
| [Better Third Person](https://modrinth.com/mod/better-third-person) | Aim the wand where your third-person crosshair points, then let God Wand control the cutscene. |
| [Shoulder Surfing Reloaded](https://modrinth.com/mod/shoulder-surfing-reloaded) | Aim over the shoulder and let God Wand control the cutscene. |
| [First-person Model](https://modrinth.com/mod/first-person-model) | Hides your first-person body for scenes where it would block the view. |

Choose either Better Third Person or Shoulder Surfing Reloaded 5.3.1. That version of Shoulder Surfing marks the two mods as incompatible.

## Settings

Minecraft creates `config/godwand_anim_compat-client.properties` after the first launch. Each integration starts enabled. Set its entry to `false` and restart the game to turn it off. For example, `bettercombat=false` turns off the Better Combat integration, and `playeranimator=false` turns off the bundled cast poses.

For updates, see the [changelog](CHANGELOG.md).

<details>
<summary>For Yes Steve Model creators</summary>

The addon exposes the current spell pose as `v.godwand_cast_pose` in Yes Steve Model 2.6.5. Bind your own animations to the values below. For Fuga, use `17` for the opening hand pose, begin blending into `5` when the arrow forms just after charge tick 144, and use `6` when it fires. The original transition settles at tick 190. For the local player, inspect the value with `/ysmclient molang execute v.godwand_cast_pose`.

On YSM 2.6.5, the addon publishes `v.godwand_cast_pose` for each rendered player whose custom model is active. Use `v.godwand_cast_pose == 17` for Fuga's opening hand ritual and `v.godwand_cast_pose == 5` for the bow draw once the arrow starts forming after charge tick 144. Return to your normal animation graph on pose `0`. For debugging on the local player, use `/ysmclient molang execute v.godwand_cast_pose`.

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

Use JDK 17 and 21 toolchains. The build locates the two God Wand 1.8.1 JARs in `libs/`, the directory set by `-PgodWandDir=...`, or the local God Wand release directory already configured in Gradle.

```powershell
.\gradlew.bat test build --no-daemon --max-workers=1 --console=plain
```

The JARs are written to `forge-1.20.1/build/libs/` and `neoforge-1.21.1/build/libs/`.

</details>
