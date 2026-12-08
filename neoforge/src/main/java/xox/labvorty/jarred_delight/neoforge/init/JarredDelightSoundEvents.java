package xox.labvorty.jarred_delight.neoforge.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.jarred_delight.JarredDelightMod;

public class JarredDelightSoundEvents {
    private static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, JarredDelightMod.MOD_ID);
    private static final DeferredHolder<SoundEvent, SoundEvent> JAR_OPEN = SOUND_EVENTS.register(
            "jar.open",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jarred_delight", "jar.open"))
    );
    private static final DeferredHolder<SoundEvent, SoundEvent> JAR_CLOSE = SOUND_EVENTS.register(
            "jar.close",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jarred_delight", "jar.close"))
    );

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
        xox.labvorty.jarred_delight.init.JarredDelightSoundEvents.JAR_OPEN = JAR_OPEN;
        xox.labvorty.jarred_delight.init.JarredDelightSoundEvents.JAR_CLOSE = JAR_CLOSE;
    }
}
