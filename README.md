# zaZOOMlenie

An independently implemented client-side zoom mod for Minecraft 26.4.

The project is inspired by the general idea of configurable Minecraft zoom
mods. It does not reuse code, assets, or project files from other mods.

## Features

- Hold the configurable Zoom key (C by default) for smooth gameplay zoom.
- Mouse movement sensitivity scales down with gameplay zoom.
- Zoom-out uses the player's configured Minecraft field of view without a
  hard-coded upper cap.
- With zoom-out enabled, crossing the 110° threshold smoothly moves the camera
  through three 45° overhead distances (2, 4, and 8 blocks); scrolling
  back restores regular zoom. The camera is clipped against blocks to avoid
  viewing through walls.
- Use the mouse wheel while zooming for 10% relative gameplay zoom steps.
- Enable screen zoom and bind its separate Screen Zoom key in Controls or
  Mod Menu settings (unbound by default); use the mouse wheel for 20% relative
  steps and move the cursor to pan around the screen.
- Screen zoom starts at 2× when enabled; screen zoom animation has its own
  setting.
- The inventory player preview scales and moves with the rest of the interface.
- Configure zoom values from Mod Menu when it is installed, with an individual
  reset-to-default button for every option.
- Configure zoom limits and transition behavior in `config/zaZOOMlenie.json`.
The maximum gameplay zoom can be set up to 10,000×.

The configuration file is created on first launch. It supports `defaultZoom`,
`maxZoom`, `worldScrollSensitivity`, `transitionSpeed`, `defaultScreenZoom`,
`screenTransitionSpeed`, `maxScreenZoom`, `gameplayZoomEnabled`, `allowZoomOut`, `screenZoomEnabled`, `resumeZoom`,
`zoomAnimationEnabled`, `screenZoomAnimationEnabled`, and
`cinematicCameraEnabled`.
`transitionSpeed` and `screenTransitionSpeed` independently control gameplay
and screen zoom animation speed.

## Build

Use Java 25 and run `gradlew.bat build` on Windows. The distributable jar is
written to `build/libs/`.
