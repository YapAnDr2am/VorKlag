# VorKlag Client (Fabric 1.21.11) - stage 1

- Menu: Right Shift (changeable) or `/vk`. Panic: Right Ctrl (changeable) - hides menu, HUD and switches modules off; press again to restore.
- HUD editor: sidebar button "HUD Editor" or `/vk hud`. Drag blocks, scale (corner handle / wheel / buttons), gradient background modes.
- Binds are internal only (nothing is added to vanilla controls / options.txt). Click `[-]` next to a module, press a key. Right click the chip = Toggle/Hold.
- Profiles: Configs tab or `/vk config save|load|list|delete <name>`.
- Config: .minecraft/config/vorklag.json, profiles: config/vorklag/profiles/

Build: push to GitHub -> Actions -> Build VorKlag Client -> Artifacts. Needs Fabric Loader 0.18+, Fabric API 0.141.1+1.21.11.
