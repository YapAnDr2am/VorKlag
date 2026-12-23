package dev.vorklag;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.vorklag.config.ConfigManager;
import dev.vorklag.gui.ClickGui;
import dev.vorklag.gui.HudEditor;
import dev.vorklag.gui.HudRenderer;
import dev.vorklag.module.Module;
import dev.vorklag.module.ModuleManager;
import dev.vorklag.module.client.ClientSettings;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Friends;
import dev.vorklag.util.Keys;
import dev.vorklag.util.Panic;
import dev.vorklag.util.Session;
import dev.vorklag.util.WaypointStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class VorKlagClient implements ClientModInitializer {
    private static boolean openGui, openHud;
    private boolean menuDown, panicDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        HudElementRegistry.addLast(Identifier.of("vorklag", "hud"), HudRenderer::render);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("vk")
                        .executes(ctx -> {
                            if (!Panic.active) openGui = true;
                            return 1;
                        })
                        .then(ClientCommandManager.literal("hud").executes(ctx -> {
                            if (!Panic.active) openHud = true;
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("panic").executes(ctx -> {
                            Panic.toggle();
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("toggle")
                                .then(ClientCommandManager.argument("module", StringArgumentType.word())
                                        .executes(ctx -> {
                                            if (Panic.active) return 0;
                                            String name = StringArgumentType.getString(ctx, "module");
                                            Module m = ModuleManager.byName(name);
                                            if (m == null) {
                                                say(ctx, "Unknown module: " + name);
                                            } else {
                                                m.toggle();
                                                ModuleManager.save();
                                            }
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("waypoint")
                                .then(ClientCommandManager.literal("list").executes(ctx -> {
                                    if (Panic.active) return 0;
                                    StringBuilder sb = new StringBuilder();
                                    for (var w : WaypointStore.LIST) {
                                        if (w.dim.equals(WaypointStore.dimension())) sb.append(w.name).append(" (").append((int) w.x).append(' ').append((int) w.y).append(' ').append((int) w.z).append(")  ");
                                    }
                                    say(ctx, sb.length() == 0 ? "No waypoints here" : sb.toString());
                                    return 1;
                                }))
                                .then(ClientCommandManager.literal("add")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    if (Panic.active) return 0;
                                                    var p = MinecraftClient.getInstance().player;
                                                    if (p == null) return 0;
                                                    String n = StringArgumentType.getString(ctx, "name");
                                                    WaypointStore.add(n, p.getX(), p.getY(), p.getZ());
                                                    ModuleManager.save();
                                                    say(ctx, "Waypoint " + n + " added");
                                                    return 1;
                                                })))
                                .then(ClientCommandManager.literal("remove")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    if (Panic.active) return 0;
                                                    String n = StringArgumentType.getString(ctx, "name");
                                                    say(ctx, WaypointStore.remove(n) ? "Removed " + n : "Not found");
                                                    ModuleManager.save();
                                                    return 1;
                                                }))))
                        .then(ClientCommandManager.literal("friend")
                                .then(ClientCommandManager.literal("list").executes(ctx -> {
                                    if (Panic.active) return 0;
                                    var l = Friends.list();
                                    say(ctx, l.isEmpty() ? "No friends" : "Friends: " + String.join(", ", l));
                                    return 1;
                                }))
                                .then(ClientCommandManager.literal("add")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    if (Panic.active) return 0;
                                                    String n = StringArgumentType.getString(ctx, "name");
                                                    say(ctx, Friends.add(n) ? "Added " + n : "Already a friend");
                                                    ModuleManager.save();
                                                    return 1;
                                                })))
                                .then(ClientCommandManager.literal("remove")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    if (Panic.active) return 0;
                                                    String n = StringArgumentType.getString(ctx, "name");
                                                    say(ctx, Friends.remove(n) ? "Removed " + n : "Not in the list");
                                                    ModuleManager.save();
                                                    return 1;
                                                }))))
                        .then(ClientCommandManager.literal("config")
                                .then(ClientCommandManager.literal("list").executes(ctx -> {
                                    if (Panic.active) return 0;
                                    var l = ConfigManager.list();
                                    say(ctx, l.isEmpty() ? "No profiles" : "Profiles: " + String.join(", ", l));
                                    return 1;
                                }))
                                .then(ClientCommandManager.literal("save")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    if (Panic.active) return 0;
                                                    String n = StringArgumentType.getString(ctx, "name");
                                                    say(ctx, ConfigManager.save(n) ? "Saved " + ConfigManager.clean(n) : "Could not save");
                                                    return 1;
                                                })))
                                .then(ClientCommandManager.literal("load")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    if (Panic.active) return 0;
                                                    String n = StringArgumentType.getString(ctx, "name");
                                                    say(ctx, ConfigManager.load(n) ? "Loaded " + ConfigManager.clean(n) : "Profile not found");
                                                    return 1;
                                                })))
                                .then(ClientCommandManager.literal("delete")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    if (Panic.active) return 0;
                                                    String n = StringArgumentType.getString(ctx, "name");
                                                    say(ctx, ConfigManager.delete(n) ? "Deleted " + ConfigManager.clean(n) : "Profile not found");
                                                    return 1;
                                                }))))));
    }

    private static void say(CommandContext<FabricClientCommandSource> ctx, String msg) {
        ctx.getSource().sendFeedback(Text.literal("[VorKlag] " + msg));
    }

    private void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        ClientSettings cs = ClientSettings.INSTANCE;
        EntityTracker.tick(mc);

        boolean pd = cs != null && Keys.down(cs.panicKey.value);
        if (pd && !panicDown && !(mc.currentScreen instanceof ChatScreen)) Panic.toggle();
        panicDown = pd;
        if (Panic.active) return;

        boolean md = cs != null && Keys.down(cs.menuKey.value);
        if (md && !menuDown && mc.currentScreen == null) openGui = true;
        menuDown = md;

        if (mc.currentScreen == null) {
            if (openGui) {
                openGui = false;
                mc.setScreen(new ClickGui());
            } else if (openHud) {
                openHud = false;
                mc.setScreen(new HudEditor());
            }
        }

        ModuleManager.pollBinds(mc);
        Session.tick(mc);
        ModuleManager.tick();
    }
}
