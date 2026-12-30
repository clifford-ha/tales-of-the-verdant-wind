package cliffordha.totvw.registry;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.util.EffectManager;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import static cliffordha.totvw.TOTVW.sendClassRegisterLog;

public class VWParticles {
    public static final SimpleParticleType BENEDICTION_TRIGGER = registerParticle("benediction_trigger");
    public static final SimpleParticleType VERDANT_BIOMES_AMBIENCE = registerParticle("verdant_biomes_ambience");
    public static final SimpleParticleType VERIXIUM_POWDER_RAIN = registerParticle("verixium_powder_rain");
    public static final SimpleParticleType MIGHT_PARALYZE = registerParticle("might_paralyze");
    public static final SimpleParticleType EXT_SNOWFLAKE = registerParticle("ext_snowflake");


    private static SimpleParticleType registerParticle(String name, SimpleParticleType particleType) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, TOTVW.registerID(name), particleType);
    }
    private static SimpleParticleType registerParticle(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, TOTVW.registerID(name), FabricParticleTypes.simple());
    }
    public static void showBlessingParticle(Level level, LivingEntity entity, int frequency) {
        if (level instanceof ServerLevel serverLevel) showBlessingParticle(serverLevel, entity, frequency);
    }
    public static void showBlessingParticle(ServerLevel level, LivingEntity entity, int frequency) {
        DustParticleOptions dust = new DustParticleOptions(VWColors.VERDANT_WIND, level.getRandom().nextFloat() + 0.5f);
        EffectManager.sendParticles(dust, level, entity.blockPosition(), 4 * (frequency + 1), 1);
    }

    public static void register() {
        sendClassRegisterLog("Particles");
    }
}