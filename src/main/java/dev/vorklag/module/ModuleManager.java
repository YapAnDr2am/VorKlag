package dev.vorklag.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.vorklag.hud.HudManager;
import dev.vorklag.module.client.ClientSettings;
import dev.vorklag.module.combat.*;
import dev.vorklag.module.movement.*;
import dev.vorklag.module.player.*;
import dev.vorklag.module.render.*;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Friends;
import dev.vorklag.util.Keys;
import dev.vorklag.util.WaypointStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModuleManager {
    public static final Logger LOG = LoggerFactory.getLogger("VorKlag");
    public static final List<Module> MODULES = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ModuleManager() {
    }

    public static void init() {
        MODULES.add(new AttackAura());
        MODULES.add(new TriggerBot());
        MODULES.add(new AutoClicker());
        MODULES.add(new AimAssist());
        MODULES.add(new BowAimbot());
        MODULES.add(new Criticals());
        MODULES.add(new AutoWeapon());
        MODULES.add(new HitboxExpand());
        MODULES.add(new TargetStrafe());
        MODULES.add(new AutoTotem());
        MODULES.add(new AutoPot());
        MODULES.add(new AutoShield());
        MODULES.add(new AutoCrystal());
        MODULES.add(new AutoGG());
        MODULES.add(new Teams());
        MODULES.add(new AntiBot());
        MODULES.add(new Velocity());
        MODULES.add(new Sprint());
        MODULES.add(new Speed());
        MODULES.add(new Fly());
        MODULES.add(new NoFall());
        MODULES.add(new Step());
        MODULES.add(new NoSlow());
        MODULES.add(new Spider());
        MODULES.add(new Parkour());
        MODULES.add(new ElytraFly());
        MODULES.add(new AntiVoid());
        MODULES.add(new Strafe());
        MODULES.add(new FastPlace());
        MODULES.add(new Scaffold());
        MODULES.add(new AutoBridge());
        MODULES.add(new AutoEat());
        MODULES.add(new AutoArmor());
        MODULES.add(new AutoTool());
        MODULES.add(new ChestStealer());
        MODULES.add(new InvCleaner());
        MODULES.add(new AutoRespawn());
        MODULES.add(new AutoFish());
        MODULES.add(new AntiAFK());
        MODULES.add(new AutoReplenish());
        MODULES.add(new ElytraSwap());
        MODULES.add(new AutoFarm());
        MODULES.add(new ESP());
        MODULES.add(new Fullbright());
        MODULES.add(new Tracers());
        MODULES.add(new Nametags());
        MODULES.add(new DamageNumbers());
        MODULES.add(new ChinaHat());
        MODULES.add(new SkeletonESP());
        MODULES.add(new BoxESP());
        MODULES.add(new HealthBars());
        MODULES.add(new ItemESP());
        MODULES.add(new StorageESP());
        MODULES.add(new Xray());
        MODULES.add(new Trajectories());
        MODULES.add(new HitboxShow());
        MODULES.add(new Waypoints());
        MODULES.add(new LightLevelOverlay());
        MODULES.add(new ChunkBorders());
        MODULES.add(new BlockHighlight());
        MODULES.add(new Trail());
        MODULES.add(new Hitmarker());
        MODULES.add(new KillEffects());
        MODULES.add(new TotemPop());
        MODULES.add(new LowHealth());
        MODULES.add(new Crosshair());
        MODULES.add(new Zoom());
        MODULES.add(new FovChanger());
        MODULES.add(new NoBob());
        MODULES.add(new CameraClip());
        MODULES.add(new Freecam());
        MODULES.add(new NoHurtCam());
        MODULES.add(new SwingSpeed());
        MODULES.add(new Weather());
        MODULES.add(new SafeWalk());
        MODULES.add(new DeathCoordinates());
        MODULES.add(new Hud());
        MODULES.add(new ClientSettings());
        HudManager.init();
        load();
    }

    public static List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.category == c) out.add(m);
        return out;
    }

    public static Module byName(String n) {
        String k = n.replace(" ", "");
        for (Module m : MODULES) if (m.name.replace(" ", "").equalsIgnoreCase(k)) return m;
        return null;
    }

    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        for (Module m : MODULES) {
            if (!m.enabled) continue;
            try {
                m.onTick();
            } catch (Throwable t) {
                LOG.error("Module {} crashed and was disabled", m.name, t);
                m.enabled = false;
            }
        }
    }

    /** Keyboard binds (internal, nothing is registered in vanilla controls). */
    public static void pollBinds(MinecraftClient mc) {
        boolean free = mc.currentScreen == null;
        for (Module m : MODULES) {
            if (m.bind <= 0 || m.alwaysOn) {
                continue;
            }
            boolean d = Keys.down(m.bind);
            if (free) {
                if (m.hold) {
                    if (d != m.bindDown) m.setEnabled(d);
                } else if (d && !m.bindDown) {
                    m.toggle();
                }
            }
            m.bindDown = d;
        }
    }

    // ---------------------------------------------------------------- json / files

    public static JsonObject toJson(boolean includeClient) {
        JsonObject root = new JsonObject();
        JsonObject mods = new JsonObject();
        for (Module m : MODULES) {
            if (!includeClient && m.category == Category.CLIENT) continue;
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("bind", m.bind);
            o.addProperty("hold", m.hold);
            for (Setting s : m.settings) s.save(o);
            mods.add(m.name, o);
        }
        root.add("modules", mods);
        root.add("hud", HudManager.toJson());
        if (includeClient) {
            root.add("friends", Friends.toJson());
            root.add("waypoints", WaypointStore.toJson());
        }
        return root;
    }

    public static void fromJson(JsonObject root, boolean includeClient, boolean live) {
        JsonObject mods = root.has("modules") && root.get("modules").isJsonObject()
                ? root.getAsJsonObject("modules") : root;
        for (Module m : MODULES) {
            if (!includeClient && m.category == Category.CLIENT) continue;
            JsonElement e = mods.get(m.name);
            if (e == null || !e.isJsonObject()) continue;
            JsonObject o = e.getAsJsonObject();
            for (Setting s : m.settings) s.load(o);
            JsonElement b = o.get("bind");
            if (b != null && b.isJsonPrimitive()) m.bind = b.getAsInt();
            JsonElement h = o.get("hold");
            if (h != null && h.isJsonPrimitive()) m.hold = h.getAsBoolean();
            JsonElement en = o.get("enabled");
            if (en != null && en.isJsonPrimitive() && !m.alwaysOn) {
                boolean v = en.getAsBoolean();
                if (live) m.setEnabledSilent(v);
                else m.enabled = v;
            }
        }
        if (root.has("hud") && root.get("hud").isJsonObject()) HudManager.fromJson(root.getAsJsonObject("hud"));
        if (includeClient && root.has("waypoints") && root.get("waypoints").isJsonArray()) WaypointStore.fromJson(root.getAsJsonArray("waypoints"));
        if (includeClient && root.has("friends") && root.get("friends").isJsonArray()) Friends.fromJson(root.getAsJsonArray("friends"));
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("vorklag.json");
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(toJson(true)));
        } catch (Throwable t) {
            LOG.error("Failed to save config", t);
        }
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) {
                Hud.INSTANCE.enabled = true;
                return;
            }
            fromJson(JsonParser.parseString(Files.readString(f)).getAsJsonObject(), true, false);
        } catch (Throwable t) {
            LOG.error("Failed to load config", t);
        }
    }

    public static String pretty(JsonObject o) {
        return GSON.toJson(o);
    }
}
