# Changelog

## 1.0.5

- Supports Crimson Shrine and Event Horizon with God Wand 1.10.0 API v5. Compatible Yes Steve Model rigs follow the original gestures, and the wand hides during the hand seals.
- PlayerAnimator, Player Animation Library, and EMF player packs give God Wand control of the domain gestures. Compatible camera mods give up control during the directed shots.

## 1.0.4

- With Punchy! installed, the God Wand keeps its own first-person pose and cast motions, including during Block Wings flight. Punchy still animates your other items. Set `punchy=false` to let Punchy animate the wand too.

## 1.0.3

- Added support for Ice Domain's opening cast, Frost Lance dive, Frost Aura, and World Slash. Ice Domain requires God Wand 1.9.0 or newer.
- Yes Steve Model follows World Slash's hand and head movement on rigs based on Default. The wand stays hidden while the ice sword is in use.
- Third-person camera mods and First-person Model yield during Ice Domain camera shots.

## 1.0.2

- Animates each supported Yes Steve Model arm independently, including models with forearm item anchors or extra finger joints.
- Change compatibility settings from God Wand's Addons tab on builds that include it.
- Player animation packs that use Entity Model Features can yield during God Wand casts and wing flight. Your pack's player model comes back when the cast or flight ends.
- Restores the original hand movements and wing flight poses when using Entity Model Features with PlayerAnimator.
- Smooths arm movement between wand animation poses, including when holding a Block Dominion formation.
- Fixed movement with Better Third Person so you can still strafe and walk backward while aiming or after firing Hollow Purple.

## 1.0.1

- Yes Steve Model 2.6.5 can play God Wand spell poses automatically on custom models built with the same rig as **Default**. This works on Forge 1.20.1 and NeoForge 1.21.1.
- More Yes Steve Model packs get basic casting gestures when the addon can identify both arms and held-item anchors. Packs can still use their own spell animations. See the [README](README.md) for the model setup.
- NeoForge 26.3 keeps God Wand's original poses during staged spells, cutscenes, and Block Dominion wing flight when Player Animation Library is installed.
- With Better Combat, Forge 1.20.1 and NeoForge 1.21.1 also keep God Wand's original spell animations and wing flight poses.
- Removed Epic Fight integration from the addon. If you use Epic Fight, leave Battle Mode before casting left-click wand skills such as Blue or Block Dominion.

## 1.0.0

First version for **Forge 1.20.1**, **NeoForge 1.21.1**, and **NeoForge 26.3**. Requires **God Wand 1.8.1 or newer**.

- **Epic Fight and playerAnimator:** Added wand casting animations. Fuga keeps its two-hand wind-up and switches to the bow stance as the arrow forms. Epic Fight gives the cutscene camera room to play and pauses lock-on during the scene.
- **Better Combat:** Keep your normal wand swings between spells. God Wand handles left-click actions for Blue and Block Dominion, and Better Combat swings pause during casts.
- **Better Third Person and Shoulder Surfing Reloaded:** Aim with your third-person crosshair. God Wand controls the camera during its cutscenes.
- **First-person Model:** Your body stays out of the shot when God Wand needs a clear view.
- **Yes Steve Model:** The Default model and custom models with the same rig automatically follow God Wand's casting motions, including Fuga's two-hand wind-up, I Am Atomic, Silent Gate, Sword Rain, and Block Dominion wing flight. Models with a different rig can add their own spell animations.
- **On NeoForge 26.3:** Cast poses run through Player Animation Library. Better Combat, Shoulder Surfing Reloaded, and First-person Model are supported. See the [README](README.md) for the full list by version.
- Each integration can be turned off separately in the addon settings file.
