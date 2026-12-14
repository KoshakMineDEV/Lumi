package cn.nukkit.entity.effect;

import java.awt.Color;

public class EffectFreezing extends Effect {

    public EffectFreezing() {
        super(EffectType.FREEZING, "%effect.freezing", new Color(158, 238, 238), true);
    }
}
