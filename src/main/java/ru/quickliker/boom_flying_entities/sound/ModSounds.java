package ru.quickliker.boom_flying_entities.sound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ModSounds {

    public static final Identifier CREEPER_CUSTOM_ID =
            Identifier.of("boom_flying_entities", "creeper_custom");

    public static final SoundEvent CREEPER_CUSTOM =
            SoundEvent.of(CREEPER_CUSTOM_ID);

    private ModSounds() {
    }

    public static void register() {
        Registry.register(
                Registries.SOUND_EVENT,
                CREEPER_CUSTOM_ID,
                CREEPER_CUSTOM
        );
    }
}