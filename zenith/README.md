# Zenith Client 3.2 — Minecraft 1.21.11 / Fabric

Autorski klient Fabric z zachowanym, ciemnym GUI Zenith (fioletowy motyw, karty modułów, Right Shift).

## Build

- Java 21
- Minecraft 1.21.11
- Fabric Loader + Fabric API
- GitHub Actions: `.github/workflows/build.yml`

Po wypchnięciu projektu na GitHub uruchom workflow **Build Zenith Client**. Gotowy JAR pojawi się w artefaktach.

## Kategorie i moduły w GUI

- Combat: KillAura, AutoClicker, TriggerBot, AimAssist, Velocity, Criticals
- Movement: Toggle Sprint, Speed, Fly, LongJump, Step, NoFall
- Player: Scaffold, Nuker, AutoTrap, AutoWeb, FastPlace, FastBreak
- Render: Nametags, Xray, ESP, Fullbright, Tracers, StorageESP
- World: Bomba, Timer, FastMine, NoSlow, AntiAFK, Blink
- HUD: FPS, CPS, Coordinates, Ping, Keystrokes, Armor HUD
- Misc: AutoTotem, AutoArmor, AutoEat, InventoryMove, Freecam, AutoFish

## Ważne — stan implementacji

GUI, kategorie, przełączniki i zapisywanie ustawień są przygotowane. W tej wersji działają już: menu Right Shift, Toggle Sprint, Fullbright oraz elementy HUD (FPS/CPS/Coordinates/Ping/Keystrokes/Armor HUD). Pozostałe moduły są na razie zarejestrowanymi przełącznikami/interfejsem — ich mechaniki nie zostały jeszcze zaimplementowane. Nie należy traktować samego włączenia przełącznika jako działającego cheata.

Ustawienia zapisują się w `config/zenith-client.properties`.
