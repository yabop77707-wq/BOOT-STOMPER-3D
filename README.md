# BOOT STOMPER 3D

A small Godot 4 mobile-friendly 3D prototype: play as a giant furry in oversized rubber boots and flatten abandoned cars in a scrapyard.

## Run locally
1. Install Godot 4.3 or later.
2. Clone this repository and open `project.godot`.
3. Press F6/F5 to run the scene.

## Controls
- Keyboard: WASD or arrow keys to move; Space to stomp.
- Touch: directional buttons at lower-left; STOMP button at lower-right.
- Walk close to a car and stomp to squash it. Each car counts once.

## Android
The project is configured for Godot's Compatibility renderer. To export an APK, install the Android build template and configure an Android export preset in Godot Editor (Project > Export). The GitHub workflow in this repository performs a headless validation; Android export still requires a configured Android SDK/export preset.

## Prototype note
The character and vehicles are procedural placeholder meshes made in Godot, not final artist-made assets. The game loop, controls, scrapyard and squash scoring are the first playable prototype.
