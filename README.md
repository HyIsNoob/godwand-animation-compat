# God Wand: Animation & Camera Compat

Cast God Wand spells with your favorite combat, camera, and player model mods. Fuga keeps its two-hand wind-up before you draw the bow, and God Wand takes over the camera for its cutscenes.

## Install

1. Pick the addon JAR for **Forge 1.20.1**, **NeoForge 1.21.1**, or **NeoForge 26.3**.
2. Put it in your `mods` folder with **God Wand 1.8.1 or newer** for the same Minecraft version and loader. [Get God Wand](https://www.curseforge.com/minecraft/mc-mods/god-wand/files/all)
3. Add the compatible mods you want to play with, along with any requirements listed on their download pages.

If you use Epic Fight, switch out of Battle Mode before casting with God Wand. Battle Mode can take over the left-click input used by wand skills.

## What works together

| Optional mod or resource pack | What changes in-game | Minecraft versions |
| --- | --- | --- |
| [Better Combat](https://modrinth.com/mod/better-combat) | The wand keeps its regular swings between spells. God Wand handles left click for Blue and Block Dominion and drives its original spell animations and wing flight poses. | All three |
| [playerAnimator](https://modrinth.com/mod/playeranimator) | Adds wand poses for spells like Fuga, Atomic, and Block Dominion. With Better Combat enabled, these spells use their original God Wand animations. | 1.20.1, 1.21.1 |
| [Player Animation Library](https://modrinth.com/mod/player-animation-library) | Adds wand holding and generic charge poses. God Wand drives its staged spell poses and Block Dominion wing flight. Better Combat on 26.3 also needs this library. | 26.3 |
| [Yes Steve Model](https://modrinth.com/mod/yes-steve-model) | **Default** and matching models get full spell and flight poses. Other models with recognizable arm and hand joints get basic casting gestures. | 1.20.1, 1.21.1 |
| Fresh Animations: Player Extension and Fresh Moves (EMF + ETF) | The pack animates everyday movement. In third person, the addon switches to the regular Minecraft player model during wand casts and Block Dominion wing flight, then brings back the pack's model and animations afterward. | All three |
| [Better Third Person](https://modrinth.com/mod/better-third-person) | Aim the wand where your third-person crosshair points, then let God Wand control the cutscene. | 1.20.1, 1.21.1 |
| [Shoulder Surfing Reloaded](https://modrinth.com/mod/shoulder-surfing-reloaded) | Aim over the shoulder and let God Wand control the cutscene. | All three |
| [First-person Model](https://modrinth.com/mod/first-person-model) | Hides your first-person body for scenes where it would block the view. | All three |
| [Punchy!](https://modrinth.com/mod/punchy-fpa) | Keeps the God Wand's own first-person pose and cast motions, including Block Wings flight. Punchy still animates your other items. | 1.20.1, 1.21.1 |

Choose either Better Third Person or Shoulder Surfing Reloaded 5.3.1. That version of Shoulder Surfing marks the two mods as incompatible.

Ice Domain support is available with **God Wand 1.9.0** and this addon **1.0.3**. World Slash uses God Wand's original pose so the hands follow the ice sword. Yes Steve Model hides the wand while the temporary sword is out.

For Crimson Shrine and Event Horizon, use **God Wand 1.10.0 with API v5** and this addon **1.0.5**. The spells keep God Wand's original hand seals and slashing motions.

To use Fresh Animations: Player Extension, install Entity Model Features (EMF) and Entity Texture Features (ETF), then enable the pack in Minecraft's Resource Packs menu. [Player Extension](https://www.curseforge.com/minecraft/texture-packs/fa-player-extension) · [EMF](https://modrinth.com/mod/entity-model-features) · [ETF](https://modrinth.com/mod/entitytexturefeatures)

## Settings

On God Wand builds with the Addons tab, open **Mods → God Wand → Config → Addons** and look for **God Wand: Animation & Camera Compat**. Change the integration toggles, then click **Apply** or **Done** and restart Minecraft. **Reset** restores the defaults for the toggles shown.

Minecraft creates `config/godwand_anim_compat-client.properties` after the first launch. Each integration starts enabled. Set its entry to `false` and restart the game to turn it off. `bettercombat=false` turns off the Better Combat integration. For the bundled cast poses, use `playeranimator=false` on 1.20.1 and 1.21.1, or `player_animation_library=false` on 26.3.

The EMF integration is optional and uses EMF 3.3.15's animation API. It applies to player resource packs loaded by EMF. Set `entity_model_features=false` to turn off the model switch.

For updates, see the [changelog](CHANGELOG.md).

<details>
<summary>For Yes Steve Model creators</summary>

On 1.20.1 and 1.21.1, the addon exposes the current spell pose as `v.godwand_cast_pose` in Yes Steve Model 2.6.5. **Default** and custom models with matching body joints and held-item anchors get the full spell poses automatically. On other models, the addon checks each arm separately. An item anchor can attach directly to the forearm or through a hand with extra finger joints. The model supplies its own finger, head, body, and leg movements.

To use your own spell animations on a different rig, add `ysm_custom_arms=false` to `config/godwand_anim_compat-client.properties` and restart Minecraft. The Molang variable stays available. For Fuga, use `17` for the opening hand pose, blend into `5` after charge tick 144 as the arrow forms, and use `6` when it fires. Return to your normal animation graph on `0`. For the local player, inspect the value with `/ysmclient molang execute v.godwand_cast_pose`.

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
| 18 | Ice Domain opening cast | 19 | Ice Domain dive |
| 20 | Ice Domain aura | 21 | Ice Domain slash |
| 22 | Crimson Shrine opening | 23 | Crimson Shrine attack |
| 24 | Event Horizon opening | | |

Ice Domain requires God Wand API v3. Slot 17 stays reserved for Fuga. The four Ice Domain poses use slots 18–21 in Molang, corresponding to God Wand's pose ordinals 17–20.

Crimson Shrine and Event Horizon use God Wand API v5. `v.godwand_cast_phase` follows the opening gesture for either domain (`0` raise, `1` hold, `2` release). During Crimson Shrine attacks, `0` is Rend, `1` Cleave, `2` World Slash charge, and `3` World Slash release. The phase resets to `0` when the pose ends.

</details>

<details>
<summary>Build from source</summary>

Use JDK 17, 21, and 25 toolchains. The build uses the God Wand 1.10.0 JARs. Put the three release JARs in `libs/`, set `-PgodWandDir=...` to a directory with all three JARs, or build God Wand in the local `work/1.10.0` checkout configured in Gradle.

```powershell
.\gradlew.bat test build --no-daemon --max-workers=1 --console=plain
```

The full build copies the upload-ready JARs into `release/<version>/` at the repository root. To build and collect them directly, run `./gradlew collectReleaseJars` (`.\gradlew.bat collectReleaseJars` on Windows).

On Windows, choose **Copy current JARs to SKlauncher** in `release.bat` or run `./release.bat --install-sklauncher` from the repository root. Add `--build` to build before copying. The script matches installed instances by Minecraft version and loader. If multiple instances match, put the chosen SKlauncher instance ID in the local `.sklauncher-profiles.json`, for example `{"forge-1.20.1": "forge1-20-1"}`. Previous copies of this addon are backed up in the instance directory outside `mods`.

</details>

<details>
<summary>Publish on CurseForge</summary>

Use Python 3.11 or newer. Set `CURSEFORGE_TOKEN` in the environment or in the ignored `.env` file at the repository root. Get the token from the [CurseForge author dashboard](https://authors.curseforge.com/#/tokens).

Double-click `release.bat` for the menu, or run a command from the repository root.

```powershell
.\release.bat --build --dry-run
.\release.bat --check-token
.\release.bat --upload --release-type beta
```

The script reads the version from `build.gradle` and the matching heading in `CHANGELOG.md`. It checks all three JARs under `release/<version>/` against the build outputs. Uploads target CurseForge project **1846177** and add **God Wand** as the required dependency on each file. Use `--build` with `--upload` to build and submit in a single run, or omit `--build` to submit the JARs you already tested. `--check-token` verifies API read access. CurseForge checks project upload permission on submission.

The script records accepted file IDs in `release/<version>/curseforge-uploads.json` and skips those files on subsequent runs. If a request ends without a file ID, check that exact filename in the CurseForge dashboard before retrying. Replace the pending `null` file ID with the confirmed ID, or remove its entry if CurseForge did not receive it. After an interrupted process, remove a leftover `curseforge-upload.lock` only after the process has exited and any pending receipt has been checked. For files uploaded manually, check the project file list before running the script for that same version.

</details>

## License

This addon is released under the [MIT License](LICENSE).
