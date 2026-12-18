package ru.example.hitbox.client;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import ru.example.hitbox.HitboxConfig;

public final class HitboxScreen {
    private HitboxScreen() {}

    public static Screen create(Screen parent) {
        HitboxConfig.Data d = HitboxConfig.data();

        ConfigBuilder b = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Hitbox Resizer"))
                .setSavingRunnable(HitboxScreen::onSave);
        ConfigEntryBuilder e = b.entryBuilder();

        ConfigCategory hostile = b.getOrCreateCategory(Component.literal("Враждебные"));
        sizeEntries(e, hostile, "Враждебные мобы", HitboxConfig.entry(HitboxConfig.HOSTILE));

        ConfigCategory passive = b.getOrCreateCategory(Component.literal("Мирные"));
        sizeEntries(e, passive, "Мирные мобы", HitboxConfig.entry(HitboxConfig.PASSIVE));

        ConfigCategory players = b.getOrCreateCategory(Component.literal("Игроки"));
        sizeEntries(e, players, "Игроки", HitboxConfig.entry(HitboxConfig.PLAYERS));

        ConfigCategory general = b.getOrCreateCategory(Component.literal("Общие"));
        general.addEntry(e.startBooleanToggle(Component.literal("Мод включён"), d.enabled)
                .setDefaultValue(true)
                .setSaveConsumer(v -> d.enabled = v)
                .build());
        sizeEntries(e, general, "Все остальные сущности", HitboxConfig.entry("*"));

        return b.build();
    }

    private static void sizeEntries(ConfigEntryBuilder e, ConfigCategory c, String name, HitboxConfig.Size s) {
        c.addEntry(e.startFloatField(Component.literal(name + ": ширина (x)"), s.width)
                .setDefaultValue(1f)
                .setMin(HitboxConfig.MIN)
                .setMax(HitboxConfig.MAX)
                .setSaveConsumer(v -> s.width = v)
                .build());
        c.addEntry(e.startFloatField(Component.literal(name + ": высота (x)"), s.height)
                .setDefaultValue(1f)
                .setMin(HitboxConfig.MIN)
                .setMax(HitboxConfig.MAX)
                .setSaveConsumer(v -> s.height = v)
                .build());
    }

    private static void onSave() {
        HitboxConfig.applyChanges();

        // В одиночной игре сразу пересчитываем коробки существующих сущностей.
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server != null) {
            server.execute(() -> {
                for (ServerLevel level : server.getAllLevels()) {
                    for (Entity en : level.getAllEntities()) {
                        en.refreshDimensions();
                    }
                }
            });
        }
    }
}
