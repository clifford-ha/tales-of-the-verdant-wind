package cliffordha.totvw.entity.runestone;

import cliffordha.totvw.attachment.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.wolf.Wolf;

public class RunestoneEffects {
    public void onTickRunestoneEffect(Wolf wolf, ServerLevel level, Runestone type) {
        switch (type) {
            case HAVOC -> HavocManager.havocTick(wolf, level);
            case EFFLORESCENCE -> EfflorescenceManager.efflorescenceTick(wolf, level);
            default -> {}
        }
    }
    public static RunestoneEffects INSTANCE = new RunestoneEffects();
}
