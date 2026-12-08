package xox.labvorty.jarred_delight.data.jar;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Optional;

public record JarFluidRequirement(
        Optional<Either<Fluid, TagKey<Fluid>>> target,
        int amount,
        boolean minimum,
        Optional<Integer> consume
) {
    private static final Codec<Either<Fluid, TagKey<Fluid>>> FLUID_CODEC =
            Codec.either(
                    BuiltInRegistries.FLUID.byNameCodec(),
                    TagKey.hashedCodec(Registries.FLUID)
            );

    public static final Codec<JarFluidRequirement> CODEC =
            RecordCodecBuilder.<JarFluidRequirement>create(instance ->
                    instance.group(
                            FLUID_CODEC
                                    .optionalFieldOf("fluid")
                                    .forGetter(JarFluidRequirement::target),

                            Codec.intRange(0, JarTank.CAPACITY)
                                    .optionalFieldOf("amount", 0)
                                    .forGetter(JarFluidRequirement::amount),

                            Codec.BOOL
                                    .optionalFieldOf("minimum", false)
                                    .forGetter(JarFluidRequirement::minimum),

                            Codec.intRange(0, JarTank.CAPACITY)
                                    .optionalFieldOf("consume")
                                    .forGetter(JarFluidRequirement::consume)
                    ).apply(instance, JarFluidRequirement::new)
            ).validate(JarFluidRequirement::validate);

    public static final StreamCodec<
            RegistryFriendlyByteBuf, JarFluidRequirement
            > STREAM_CODEC = StreamCodec.of(
                    JarFluidRequirement::toNetwork,
                    JarFluidRequirement::fromNetwork
            );

    public JarFluidRequirement(
            Optional<Either<Fluid, TagKey<Fluid>>> target,
            int amount
    ) {
        this(target, amount, false, Optional.empty());
    }

    private static DataResult<JarFluidRequirement> validate(
            JarFluidRequirement requirement
    ) {
        if (requirement.target().isEmpty()) {
            if (requirement.amount() != 0) {
                return DataResult.error(
                        () -> "Fluid amount must be 0 when no fluid is specified"
                );
            }

            if (requirement.consume().orElse(0) > 0) {
                return DataResult.error(
                        () -> "Cannot consume fluid without a fluid target"
                );
            }

            if (requirement.minimum()) {
                return DataResult.error(
                        () -> "Minimum amount requires a fluid target"
                );
            }

            return DataResult.success(requirement);
        }

        if (requirement.amount() <= 0) {
            return DataResult.error(
                    () -> "Required fluid amount must be greater than 0"
            );
        }

        if (requirement.target().get().left()
                .filter(fluid -> fluid == Fluids.EMPTY)
                .isPresent()) {
            return DataResult.error(
                    () -> "Use an empty fluid requirement instead of minecraft:empty"
            );
        }

        if (requirement.consume().orElse(0) > requirement.amount()) {
            return DataResult.error(
                    () -> "Consumed fluid amount cannot exceed required fluid amount"
            );
        }

        return DataResult.success(requirement);
    }

    public boolean matches(FluidContent content, int capacity) {
        if (target.isEmpty()) {
            return content.isEmpty();
        }

        if (content.isEmpty()) {
            return false;
        }

        if (amount > capacity || content.amount() > capacity) {
            return false;
        }

        if (minimum) {
            if (content.amount() < amount) {
                return false;
            }
        } else {
            if (content.amount() != amount) {
                return false;
            }
        }

        return target.get().map(
                fluid -> content.fluid() == fluid,
                tag -> content.fluid().defaultFluidState().is(tag)
        );
    }

    public boolean preservesFluid() {
        return consume.isPresent();
    }

    public int consumedAmount() {
        return consume.orElse(amount);
    }

    private static void toNetwork(
            RegistryFriendlyByteBuf buffer,
            JarFluidRequirement requirement
    ) {
        buffer.writeBoolean(requirement.target().isPresent());

        if (requirement.target().isPresent()) {
            Either<Fluid, TagKey<Fluid>> target =
                    requirement.target().get();

            boolean isTag = target.right().isPresent();

            buffer.writeBoolean(isTag);

            if (isTag) {
                buffer.writeResourceLocation(
                        target.right().orElseThrow().location()
                );
            } else {
                buffer.writeResourceLocation(
                        BuiltInRegistries.FLUID.getKey(
                                target.left().orElseThrow()
                        )
                );
            }
        }

        buffer.writeVarInt(requirement.amount());
        buffer.writeBoolean(requirement.minimum());

        ByteBufCodecs.optional(ByteBufCodecs.VAR_INT)
                .encode(buffer, requirement.consume());
    }

    private static JarFluidRequirement fromNetwork(
            RegistryFriendlyByteBuf buffer
    ) {
        Optional<Either<Fluid, TagKey<Fluid>>> target =
                Optional.empty();

        if (buffer.readBoolean()) {
            boolean isTag = buffer.readBoolean();
            ResourceLocation id = buffer.readResourceLocation();

            if (isTag) {
                target = Optional.of(
                        Either.right(
                                TagKey.create(Registries.FLUID, id)
                        )
                );
            } else {
                target = Optional.of(
                        Either.left(
                                BuiltInRegistries.FLUID.get(id)
                        )
                );
            }
        }

        int amount = buffer.readVarInt();
        boolean minimum = buffer.readBoolean();

        Optional<Integer> consume =
                ByteBufCodecs.optional(ByteBufCodecs.VAR_INT)
                        .decode(buffer);

        return new JarFluidRequirement(
                target,
                amount,
                minimum,
                consume
        );
    }
}