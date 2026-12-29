package me.matl114.hacks.modules.combat;

import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.api.ModulePath;
import me.matl114.managers.Configs;
import me.matl114.managers.config.DoubleRef;
import me.matl114.managers.config.FlagRef;
import me.matl114.managers.config.KeyBindRef;
import me.matl114.managers.input.MultiKeyBind;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 扩大其他实体的客户端判定箱（targeting margin），使准星更容易选中/攻击到目标。
 * 只影响准星目标选取，不改变碰撞箱，不影响自己。
 */
public class Hitbox extends BaseModule {
    public static Hitbox INSTANCE;

    public final ModulePath hitbox = makePath(Configs.COMBAT_CONFIG, "hitbox");

    public final FlagRef enable = flagBuilder(hitbox.add("enable")).build();

    public final KeyBindRef hotkey =
            moduleEntry(hitbox.add("hotkey"), new MultiKeyBind(), hitbox.add("enable")).build();

    public final DoubleRef expand = builder(hitbox.add("expand"), Double.class)
            .defaultValue(0.15)
            .validator(Configs.doubleRange(0, 0.5))
            .build();

    public final FlagRef playersOnly = builder(hitbox.add("players-only"), Boolean.class)
            .defaultValue(false)
            .build();

    public Hitbox() {
        super("Hitbox");
        INSTANCE = this;
        bindFlag(enable);
    }

    /** 返回该实体应额外扩大的判定数值，0 表示不扩大。 */
    public static float extraMargin(Entity entity) {
        Hitbox self = INSTANCE;
        if (self == null || !self.enable.get() || mc.player == null) return 0f;
        if (entity == mc.player) return 0f;
        if (self.playersOnly.get()) {
            if (!(entity instanceof PlayerEntity)) return 0f;
        } else if (!(entity instanceof LivingEntity)) {
            return 0f;
        }
        return self.expand.get().floatValue();
    }
}
