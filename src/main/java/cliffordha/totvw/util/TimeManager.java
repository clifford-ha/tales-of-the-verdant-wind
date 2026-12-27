package cliffordha.totvw.util;

import net.minecraft.world.level.LevelAccessor;

public class TimeManager {
    public static boolean is(LevelAccessor levelAccessor, long sec) {
        return levelAccessor.getGameTime() % (sec * 20) == 0;
    }
    public static int tickSeconds(int sec) {
        return sec * 20;
    }
    private static int tickMinutes(int min) {
        return min * tickSeconds(60);
    }
    public static int tickDuration(int min, int sec) {
        return tickMinutes(min) + tickSeconds(sec);
    }
    public static int minToSec(int min) {
        return min * 60;
    }
}
