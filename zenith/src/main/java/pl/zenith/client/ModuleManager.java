package pl.zenith.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;

public final class ModuleManager {
    public static final String SPRINT = "Toggle Sprint";
    public static final String FULLBRIGHT = "Fullbright";
    public static final String FPS = "FPS Counter";
    public static final String CPS = "CPS Counter";
    public static final String COORDS = "Coordinates";
    public static final String PING = "Ping Display";
    public static final String KEYS = "Keystrokes";
    public static final String ARMOR = "Armor HUD";

    private final List<Module> modules = new ArrayList<>();
    private final Deque<Long> clicks = new ArrayDeque<>();
    private boolean mouseWasDown;
    private boolean fullbrightWasOn;

    public void add(Module m) { modules.add(m); }
    public List<Module> all() { return List.copyOf(modules); }
    public List<Module> in(Module.Category c) { return modules.stream().filter(m -> m.category() == c).toList(); }

    public boolean isOn(String name) {
        for (Module m : modules) if (m.name().equals(name)) return m.enabled();
        return false;
    }

    public int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    public void tick(MinecraftClient client) {
        boolean down = client.currentScreen == null
            && GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !mouseWasDown) clicks.addLast(System.currentTimeMillis());
        mouseWasDown = down;
        if (client.player == null) return;

        if (isOn(SPRINT) && client.currentScreen == null && client.options.forwardKey.isPressed()) {
            client.options.sprintKey.setPressed(true);
        }

        boolean fb = isOn(FULLBRIGHT);
        if (fb) {
            if (!client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false));
            }
        } else if (fullbrightWasOn) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        fullbrightWasOn = fb;
    }

    private void module(String name, String desc, Module.Category category) {
        add(new Module(name, desc, category, false));
    }

    public void registerDefaults() {
        // COMBAT
        module("KillAura", "Automatyczne atakowanie celów", Module.Category.COMBAT);
        module("AutoClicker", "Automatyczne klikanie", Module.Category.COMBAT);
        module("TriggerBot", "Atak po najechaniu na cel", Module.Category.COMBAT);
        module("AimAssist", "Wspomaganie celowania", Module.Category.COMBAT);
        module("Velocity", "Kontrola odrzutu", Module.Category.COMBAT);
        module("Criticals", "Krytyczne trafienia", Module.Category.COMBAT);

        // MOVEMENT
        module(SPRINT, "Automatyczny sprint podczas ruchu", Module.Category.MOVEMENT);
        module("Speed", "Zwiększona prędkość poruszania", Module.Category.MOVEMENT);
        module("Fly", "Tryb latania", Module.Category.MOVEMENT);
        module("LongJump", "Wydłużony skok", Module.Category.MOVEMENT);
        module("Step", "Automatyczne pokonywanie stopni", Module.Category.MOVEMENT);
        module("NoFall", "Redukcja obrażeń od upadku", Module.Category.MOVEMENT);

        // PLAYER
        module("Scaffold", "Automatyczne stawianie bloków pod graczem", Module.Category.PLAYER);
        module("Nuker", "Niszczenie bloków w zasięgu", Module.Category.PLAYER);
        module("AutoTrap", "Automatyczne budowanie klatki", Module.Category.PLAYER);
        module("AutoWeb", "Automatyczne zastawianie pajęczyną", Module.Category.PLAYER);
        module("FastPlace", "Szybsze stawianie bloków", Module.Category.PLAYER);
        module("FastBreak", "Szybsze niszczenie bloków", Module.Category.PLAYER);

        // RENDER
        module("Nametags", "Rozszerzone nazwy graczy", Module.Category.RENDER);
        module("Xray", "Prześwietlanie wybranych bloków", Module.Category.RENDER);
        module("ESP", "Podświetlanie encji", Module.Category.RENDER);
        module(FULLBRIGHT, "Pełna jasność (widzenie w nocy)", Module.Category.RENDER);
        module("Tracers", "Linie prowadzące do graczy", Module.Category.RENDER);
        module("StorageESP", "Podświetlanie skrzyń i schowków", Module.Category.RENDER);

        // WORLD
        module("Bomba", "Moduł bomby — konfiguracja do implementacji", Module.Category.WORLD);
        module("Timer", "Modyfikacja szybkości ticków klienta", Module.Category.WORLD);
        module("FastMine", "Ułatwione kopanie", Module.Category.WORLD);
        module("NoSlow", "Brak spowolnienia podczas używania", Module.Category.WORLD);
        module("AntiAFK", "Ograniczenie wykrywania bezczynności", Module.Category.WORLD);
        module("Blink", "Buforowanie ruchu klienta", Module.Category.WORLD);

        // HUD
        add(new Module(FPS, "Wyświetla liczbę klatek na sekundę", Module.Category.HUD, true));
        add(new Module(CPS, "Wyświetla kliknięcia lewym przyciskiem", Module.Category.HUD, true));
        add(new Module(COORDS, "Pozycja XYZ gracza i kierunek", Module.Category.HUD, true));
        add(new Module(PING, "Opóźnienie do serwera", Module.Category.HUD, false));
        add(new Module(KEYS, "Podgląd klawiszy WASD i spacji", Module.Category.HUD, false));
        add(new Module(ARMOR, "Pancerz gracza na ekranie", Module.Category.HUD, false));

        // MISC
        module("AutoTotem", "Automatyczne zakładanie totemu", Module.Category.MISC);
        module("AutoArmor", "Automatyczne zakładanie pancerza", Module.Category.MISC);
        module("AutoEat", "Automatyczne jedzenie", Module.Category.MISC);
        module("InventoryMove", "Ruch podczas otwartego ekwipunku", Module.Category.MISC);
        module("Freecam", "Swobodna kamera", Module.Category.MISC);
        module("AutoFish", "Automatyczne łowienie", Module.Category.MISC);
    }

    private Path file() { return FabricLoader.getInstance().getConfigDir().resolve("zenith-client.properties"); }

    public void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(f)) {
            p.load(r);
            for (Module m : modules) {
                String v = p.getProperty(m.name());
                if (v != null) m.setEnabled(Boolean.parseBoolean(v));
            }
        } catch (IOException ignored) { }
    }

    public void save() {
        Properties p = new Properties();
        for (Module m : modules) p.setProperty(m.name(), Boolean.toString(m.enabled()));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Zenith Client settings");
        } catch (IOException ignored) { }
    }
}
