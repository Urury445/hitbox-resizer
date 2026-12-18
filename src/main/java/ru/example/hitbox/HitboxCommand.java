package ru.example.hitbox;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.Locale;

/**
 * /hitbox set <тип|all> <ширина> <высота>
 * /hitbox reset <тип|all>
 * /hitbox reload
 * /hitbox list
 * Тип: "zombie", "player", "minecraft:zombie" (в кавычках) или "all".
 */
public final class HitboxCommand {
    private HitboxCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("hitbox")
                // Если не компилируется — в 26.x проверьте актуальный способ задать права оператора.
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("set")
                        .then(Commands.argument("type", StringArgumentType.string())
                                .then(Commands.argument("width", FloatArgumentType.floatArg(HitboxConfig.MIN, HitboxConfig.MAX))
                                        .then(Commands.argument("height", FloatArgumentType.floatArg(HitboxConfig.MIN, HitboxConfig.MAX))
                                                .executes(c -> {
                                                    String id = norm(StringArgumentType.getString(c, "type"));
                                                    float w = FloatArgumentType.getFloat(c, "width");
                                                    float h = FloatArgumentType.getFloat(c, "height");
                                                    HitboxConfig.set(id, w, h);
                                                    refresh(c.getSource().getServer());
                                                    msg(c.getSource(), id + " → ширина x" + w + ", высота x" + h);
                                                    return 1;
                                                })))))
                .then(Commands.literal("reset")
                        .then(Commands.argument("type", StringArgumentType.string())
                                .executes(c -> {
                                    String id = norm(StringArgumentType.getString(c, "type"));
                                    boolean ok = HitboxConfig.reset(id);
                                    refresh(c.getSource().getServer());
                                    msg(c.getSource(), ok ? "Сброшено: " + id : "Нет записи для " + id);
                                    return ok ? 1 : 0;
                                })))
                .then(Commands.literal("reload")
                        .executes(c -> {
                            HitboxConfig.load();
                            refresh(c.getSource().getServer());
                            msg(c.getSource(), "Конфиг перезагружен");
                            return 1;
                        }))
                .then(Commands.literal("list")
                        .executes(c -> {
                            HitboxConfig.data().sizes.forEach((k, v) ->
                                    msg(c.getSource(), k + ": ширина x" + v.width + ", высота x" + v.height));
                            return 1;
                        })));
    }

    private static String norm(String s) {
        s = s.toLowerCase(Locale.ROOT).trim();
        if (s.equals("all") || s.equals("*")) return "*";
        return s.contains(":") ? s : "minecraft:" + s;
    }

    private static void msg(CommandSourceStack src, String text) {
        src.sendSuccess(() -> Component.literal(text), true);
    }

    /** Пересчитать коробки уже существующих сущностей. */
    private static void refresh(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                e.refreshDimensions();
            }
        }
    }
}
