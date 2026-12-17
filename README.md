# The Last Lily Pad

A portrait 3D pond game played with one finger. Hold to build jump distance, then release to leap. The frog aims toward the next drifting lily pad. The camera follows from above and behind.

**[Download the Android debug APK](Builds/Android/TheLastLilyPad-debug.apk)** · [Unity scene](Assets/Scenes/TheLastLilyPad.unity)

| Start | Aim | Jump |
| --- | --- | --- |
| ![Frog on the starting pad](Previews/menu.png) | ![Gold landing ring](Previews/aim.png) | ![Frog mid-jump](Previews/jump.png) |

## Play

- **Android** — Install the debug APK on Android 6.0 or later. Hold the playfield with one finger and lift to jump.
- **Unity** — Open the project with Unity 6000.7.0f1. Open the scene linked above, choose a portrait Game view, and press Play. Hold and release the mouse button or Space.

Practice on the first pad for as long as you want. The charge bar fills and drains repeatedly. The dotted arc predicts your jump. Red means you will miss, white means a safe landing, and gold means a Perfect landing. The ring follows the predicted impact point as the target moves.

After the first jump, watch the sinking timer. Pads move faster, shrink, and give you less time as you progress. If you miss or wait too long, hold to retry. Leaving the game pauses a run. Tap to resume, then charge again.

## Obstacles in version 1.1

The first two jumps give you room to practise. After that, watch the next pad and the landing ring. The ring predicts safety at touchdown, so a crocodile can still be in view when the jump becomes safe.

| Obstacle | How to cross |
| --- | --- |
| Thorn rim | Aim inside the coral circle. Landing on the outer leaves costs the run. |
| Crocodile | Keep holding while the warning is red. Release on white or gold, even if the charge bar is draining. |
| Cracked pad | The orange pad sinks in 1.5 to 1.8 seconds. Start charging as soon as you land. |
| Rapids | The turquoise pad sweeps sideways. Follow the dotted arc as the frog adjusts its aim. |
| Whirlpool | The safe circle on the purple pad expands and contracts. Aim for the centre. |

| Thorns | Crocodile | Whirlpool |
| --- | --- | --- |
| ![Thorn rim](Previews/thorns.png) | ![Crocodile crossing](Previews/croc.png) | ![Whirlpool landing](Previews/whirlpool.png) |

Every third hazard landing in a run gives one extra pearl. Four new daily challenges bring the total to nine. Clear 15 hazards, dodge three crocodiles, make five Perfect hazard landings, or clear eight hazards in one run. Each goal awards five pearls once per day.

## Score and unlocks

A normal landing gives 10 points and breaks the streak. A Perfect landing gives 25 points multiplied by the current combo. Three Perfect landings in a row earn 25, 50, and 75 points.

Earn one pearl per Perfect landing and two extra every fifth pad. Spend pearls on six frog colors, including the free Sprout frog. Daily goals award five pearls each and reset at local midnight. The high score, longest combo, wallet, unlocked frogs, selection and goals are saved on the device.

| Frog shop | Daily goals |
| --- | --- |
| ![Six frog colors](Previews/shop.png) | ![Five daily goals](Previews/daily.png) |

The previews use a desktop depth-buffer renderer with the game's triangle geometry and scripted test inputs.

## Project guide

| File | Purpose |
| --- | --- |
| [Pond.cs](Assets/Scripts/Pond.cs) | Fixed-step simulation, jumping, moving pads, procedural 3D mesh, scoring and UI |
| [TheLastLilyPad.cs](Assets/Scripts/TheLastLilyPad.cs) | Unity camera, mesh, sound, controls, and saves |
| [PondColor.shader](Assets/Resources/PondColor.shader) | Vertex colors for the built-in Unity render pipeline |
| [PondAudio](Assets/Resources/PondAudio) | Original music and six sound effects |
| [Game.java](Builds/Android/NativeSource/Game.java) | Android OpenGL ES 2.0 renderer, controls, UI, and sound |

## Rebuild the Android version

The included APK is the native OpenGL ES build. It shares the simulation and 3D mesh code with Unity. Edit Pond.cs before syncing. [Sync.py](Builds/Android/NativeSource/Sync.py) regenerates Pond.java and copies the game audio. It translates the C# subset used by this project.

Use Windows, Python 3, JDK 17, Android SDK Platform 36, and Build Tools 36.0.0. Check local tool paths in [Build.ps1](Builds/Android/NativeSource/Build.ps1) and [Test.ps1](Builds/Android/NativeSource/tests/Test.ps1). From the project root, run the following in PowerShell.

```powershell
Set-Location .\Builds\Android\NativeSource
python .\Sync.py
.\tests\Test.ps1
.\Build.ps1
Copy-Item .\TheLastLilyPad-debug.apk ..\TheLastLilyPad-debug.apk
```

The tests simulate 1,920 predicted jumps over 24 routes, hazard collisions, sinking, missed landings, combos, shop purchases, and daily resets. The build signs and verifies a local debug APK. Keep the signing key in out/debug.keystore private.

## Unity Android development build

Install Android Build Support with the SDK, NDK, and OpenJDK for this Unity version. Switch to Android in Build Profiles, then choose **The Last Lily Pad → Build Android Debug APK**. The [build script](Assets/Editor/PondAndroidBuild.cs) writes `Builds/Android/TheLastLilyPad-Unity-debug.apk`.

Both versions use `com.sijot.thelastlilypad`. Android requires matching signatures to install an update. Switching to a build with a different key may require uninstalling, which clears saved progress.

## License

Original game code, artwork, and audio are licensed under the [GNU General Public License, version 3 only](LICENSE) (`GPL-3.0-only`). Unity and third-party components retain their own licenses. The game comes without warranty to the extent permitted by law. When distributing builds, include the license and make the corresponding source available under section 6 of the GPL.

