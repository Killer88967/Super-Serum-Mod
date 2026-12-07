package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    /** ARGB tint for the solution: used for the fluid, the bucket and the mixer's color shift */
    public static final int SOLUTION_COLOR = 0xFFB040FF;

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, SuperSerumMod.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, SuperSerumMod.MODID);

    public static final DeferredHolder<FluidType, FluidType> SUPERIUM_SOLUTION_TYPE = FLUID_TYPES.register("superium_solution",
            () -> new FluidType(FluidType.Properties.create()
                    .lightLevel(8)
                    .density(1200)
                    .viscosity(1500)
                    .canDrown(true)
                    .canSwim(true)
                    .canExtinguish(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> SUPERIUM_SOLUTION = FLUIDS.register("superium_solution",
            () -> new BaseFlowingFluid.Source(ModFluids.SOLUTION_PROPERTIES));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_SUPERIUM_SOLUTION = FLUIDS.register("flowing_superium_solution",
            () -> new BaseFlowingFluid.Flowing(ModFluids.SOLUTION_PROPERTIES));

    private static final BaseFlowingFluid.Properties SOLUTION_PROPERTIES = new BaseFlowingFluid.Properties(
            SUPERIUM_SOLUTION_TYPE, SUPERIUM_SOLUTION, FLOWING_SUPERIUM_SOLUTION)
            .bucket(ModItems.SUPERIUM_SOLUTION_BUCKET)
            .block(ModBlocks.SUPERIUM_SOLUTION)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2); // spreads a bit less than water

    private ModFluids() {}

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
    }
}
