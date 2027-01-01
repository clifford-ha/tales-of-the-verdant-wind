package cliffordha.totvw.enchantment;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.entity.wolf.WolfEffects;
import net.minecraft.world.damagesource.DamageSource;

import java.util.ArrayList;
import java.util.List;

public interface EnchantmentManager {
    default void tick() {

    }

    void postAttack();

    String getRunner();

    static void tickAll(List<EnchantmentManager> enchantmentManagers) {
        for (EnchantmentManager manager : enchantmentManagers) {
            try {
                manager.tick();
            } catch (Exception e) {
                sendError(e, manager.getRunner(), 1);
            }
        }
    }

    /**
     * Shows the error once. Limited to one line since the wolf might be using the Tether buffs that
     * can clutter up the error message.
     * @param enchantmentManagers
     */
    static void runAll(List<EnchantmentManager> enchantmentManagers) {
        boolean printed = false;
        for (EnchantmentManager manager : enchantmentManagers) {
            try {
                manager.postAttack();
            } catch (Exception e) {
                if (printed) continue;
                sendError(e, manager.getRunner(), 0);
                printed = true;
            }
        }
    }
    static void tick(EnchantmentManager manager) {
        try {
            manager.tick();
        } catch (Exception e) {
            sendError(e, manager.getRunner(), 1);
        }
    }
    static void run(EnchantmentManager manager) {
        try {
            manager.postAttack();
        } catch (Exception e) {
            sendError(e, manager.getRunner(), 0);
        }
    }

    private static void sendError(Exception exception, String runner, int warn) {
        String warning = warn == 1 ? " have encountered an issue during its tick event!" : " have encountered an issue during the post attack event!";
        TOTVW.sendWarning("Enchantment Manager for " + runner + warning);

        int log = 0;
        for (StackTraceElement err : exception.getStackTrace()) {
            TOTVW.sendWarning("Issue started in " + err.getClassName() + " @" + err.getMethodName() + " in line " + err.getLineNumber());
            log++;
            if (log >= 3) break;
        }
    }
}
