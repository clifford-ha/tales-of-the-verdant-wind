package cliffordha.totvw.entity.wolf;

import cliffordha.totvw.registry.VWEnchantments;
import net.minecraft.world.entity.animal.wolf.Wolf;

//Yes, I know I'm lazy af :)
public record WolfEnchantmentRecord(
        boolean hasBenediction,
        boolean hasEnhancementKit,

        int getIgnition,
        int getPoisoning,
        int getWithering,
        int getLifting,
        int getBloodlust,
        int getMight,
        int getOozing,
        int getGnawing,
        int getArcticWinds,

        //from vanilla
        int getProtection,
        int getFireProtection,
        int getProjectileProtection,
        int getBlastProtection,
        int getMending
) {
    private static VWEnchantments ENCH = new VWEnchantments();
    public static WolfEnchantmentRecord of(Wolf wolf) {
        return new WolfEnchantmentRecord(
                ENCH.getBenediction(wolf),
                ENCH.getEnhancementKit(wolf),

                ENCH.getIgnition(wolf),
                ENCH.getPoisoning(wolf),
                ENCH.getWithering(wolf),
                ENCH.getLifting(wolf),
                ENCH.getBloodLust(wolf),
                ENCH.getMight(wolf),
                ENCH.getOozing(wolf),
                ENCH.getGnawing(wolf),
                ENCH.getArcticWinds(wolf),

                ENCH.getProtection(wolf),
                ENCH.getFireProtection(wolf),
                ENCH.getProjectileProtection(wolf),
                ENCH.getBlastProtection(wolf),
                ENCH.getMending(wolf)
        );
    }

    public boolean hasIgnition() {
        return getIgnition > 0;
    }
    public boolean hasPoisoning() {
        return getPoisoning > 0;
    }
    public boolean hasWithering() {
        return getWithering > 0;
    }
    public boolean hasLifting() {
        return getLifting > 0;
    }
    public boolean hasBloodLust() {
        return getBloodlust > 0;
    }
    public boolean hasMight() {
        return getMight > 0;
    }
    public boolean hasOozing() {
        return getOozing > 0;
    }
    public boolean hasGnawing() {
        return getGnawing > 0;
    }
    public boolean hasArcticWinds() {
        return getArcticWinds > 0;
    }
    public boolean hasProtection() {
        return getProtection > 0;
    }
    public boolean hasFireProtection() {
        return getFireProtection > 0;
    }
    public boolean hasProjectileProtection() {
        return getProjectileProtection > 0;
    }
    public boolean hasBlastProtection() {
        return getBlastProtection > 0;
    }
    public boolean hasMending() {
        return getMending > 0;
    }
}
