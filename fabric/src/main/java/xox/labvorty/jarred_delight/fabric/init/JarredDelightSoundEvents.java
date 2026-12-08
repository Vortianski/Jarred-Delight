package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import xox.labvorty.jarred_delight.JarredDelightMod;

public class JarredDelightSoundEvents {
    private static final SoundEvent JAR_OPEN = register(
            "jar.open",
            SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jarred_delight", "jar.open"))
    );
    private static final SoundEvent JAR_CLOSE = register(
            "jar.close",
            SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jarred_delight", "jar.close"))
    );

    private static <T extends SoundEvent> T register(String name, T soundEvent) {
        return Registry.register(
                BuiltInRegistries.SOUND_EVENT,
                ResourceLocation.fromNamespaceAndPath(JarredDelightMod.MOD_ID, name),
                soundEvent
        );
    }

    public static void register() {
        xox.labvorty.jarred_delight.init.JarredDelightSoundEvents.JAR_OPEN = () -> JAR_OPEN;
        xox.labvorty.jarred_delight.init.JarredDelightSoundEvents.JAR_CLOSE = () -> JAR_CLOSE;
    }
}
