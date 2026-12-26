package cliffordha.totvw.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ColorFade(int color, float opacity, float speed, FADE type) {
    public enum FADE {
        NONE(),
        IN(),
        OUT();

        public static final Codec<FADE> CODEC = Codec.STRING.xmap(FADE::valueOf, FADE::name);
    }
    public static final Codec<ColorFade> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.INT.fieldOf("color").forGetter(ColorFade::color),
                    Codec.FLOAT.fieldOf("opacity").forGetter(ColorFade::opacity),
                    Codec.FLOAT.fieldOf("speed").forGetter(ColorFade::opacity),
                    FADE.CODEC.fieldOf("type").forGetter(ColorFade::type)
            ).apply(instance, ColorFade::new)
    );
    public static ColorFade NONE = new ColorFade(-1, 0, 0, FADE.NONE);

    public static ColorFade FADE_IN = new ColorFade(0x000000, 0.0f, 0.01f, FADE.IN);
    public static ColorFade FADE_OUT = new ColorFade(0x000000, 1.0f, 0.01f, FADE.OUT);
    public static ColorFade FADE_IN_FAST = new ColorFade(0x000000, 0.0f, 0.05f, FADE.IN);
    public static ColorFade FADE_OUT_FAST = new ColorFade(0x000000, 1.0f, 0.05f, FADE.OUT);
    public static ColorFade FADE_IN_SLOW = new ColorFade(0x000000, 0.0f, 0.005f, FADE.IN);
    public static ColorFade FADE_OUT_SLOW = new ColorFade(0x000000, 1.0f, 0.005f, FADE.OUT);

    public ColorFade decrementOpacity() {
        return new ColorFade(color, Math.max(opacity - speed, 0), speed, type);
    }
    public ColorFade incrementOpacity() {
        return new ColorFade(color, Math.min(opacity + speed, 1.0f), speed, type);
    }
}
