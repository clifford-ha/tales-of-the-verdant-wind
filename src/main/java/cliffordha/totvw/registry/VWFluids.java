package cliffordha.totvw.registry;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.fluid.VerixiumFluid;
import cliffordha.totvw.util.RK;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

public class VWFluids {
    public static final FlowingFluid VERIXIUM_FLUID = initialize("verixium_fluid", new VerixiumFluid(
            Fluid.Properties.of()
                    .bucketItem(RK.create("verixium_fluid_bucket"))
                    .drag(0.6f)
    ));

    private static FlowingFluid initialize(String name, FlowingFluid fluid) {
        return Registry.register(BuiltInRegistries.FLUID, TOTVW.registerID(name), fluid);
    }

    public static void register() {
        TOTVW.sendClassRegisterLog("Fluids");
    }
}