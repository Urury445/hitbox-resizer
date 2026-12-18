package ru.example.hitbox;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HitboxMod implements ModInitializer {
    public static final String MOD_ID = "hitbox_resizer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        HitboxConfig.load();
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> HitboxCommand.register(dispatcher));
    }
}
