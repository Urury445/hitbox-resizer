package ru.example.hitbox;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Конфиг: config/hitbox_resizer.json. Ключ "*" = все сущности, иначе id типа ("minecraft:zombie"). */
public final class HitboxConfig {
    public static final float MIN = 0.1f;
    public static final float MAX = 16f;

    public static class Size {
        public float width = 1f;
        public float height = 1f;

        public Size() {}
        public Size(float w, float h) { width = w; height = h; }
    }

    public static class Data {
        public boolean enabled = true;
        public Map<String, Size> sizes = new LinkedHashMap<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final float[] NONE = new float[0];
    private static final Map<EntityType<?>, float[]> CACHE = new ConcurrentHashMap<>();
    private static volatile Data data = new Data();

    private HitboxConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("hitbox_resizer.json");
    }

    public static Data data() { return data; }

    public static void load() {
        Path f = file();
        Data loaded = null;
        if (Files.exists(f)) {
            try (Reader r = Files.newBufferedReader(f)) {
                loaded = GSON.fromJson(r, Data.class);
            } catch (Exception e) {
                HitboxMod.LOGGER.error("Не удалось прочитать конфиг, использую значения по умолчанию", e);
            }
        }
        if (loaded == null) {
            loaded = new Data();
            loaded.sizes.put("minecraft:player", new Size(1f, 1f));
            loaded.sizes.put("minecraft:zombie", new Size(1f, 1f));
            data = loaded;
            save();
        }
        if (loaded.sizes == null) loaded.sizes = new LinkedHashMap<>();
        loaded.sizes.values().forEach(s -> {
            s.width = Math.clamp(s.width, MIN, MAX);
            s.height = Math.clamp(s.height, MIN, MAX);
        });
        data = loaded;
        CACHE.clear();
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(data, w);
        } catch (IOException e) {
            HitboxMod.LOGGER.error("Не удалось сохранить конфиг", e);
        }
    }

    public static void set(String id, float width, float height) {
        data.sizes.put(id, new Size(width, height));
        CACHE.clear();
        save();
    }

    public static boolean reset(String id) {
        boolean removed = data.sizes.remove(id) != null;
        CACHE.clear();
        save();
        return removed;
    }

    /** @return {ширина, высота} множители или null, если менять не нужно. */
    public static float[] scaleFor(EntityType<?> type) {
        if (!data.enabled) return null;
        float[] r = CACHE.computeIfAbsent(type, t -> {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(t).toString();
            Size s = data.sizes.get(id);
            if (s == null) s = data.sizes.get("*");
            if (s == null || (s.width == 1f && s.height == 1f)) return NONE;
            return new float[] { s.width, s.height };
        });
        return r == NONE ? null : r;
    }
}
