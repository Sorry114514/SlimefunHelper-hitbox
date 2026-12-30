package me.matl114.hacks.modules.combat;

import me.matl114.events.Listener;
import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.api.ModulePath;
import me.matl114.managers.Configs;
import me.matl114.managers.config.FlagRef;
import me.matl114.managers.config.IntRef;
import me.matl114.managers.config.KeyBindRef;
import me.matl114.managers.input.MultiKeyBind;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;

/** 拉弓包：开启后每刻向服务端发送指定数量的拉弓（使用物品）数据包，数量可自定义。 */
public class BowPacket extends BaseModule {
    public static BowPacket INSTANCE;

    public final ModulePath bowPacket = makePath(Configs.COMBAT_CONFIG, "bow-packet");

    public final FlagRef enable = flagBuilder(bowPacket.add("enable")).build();

    public final KeyBindRef hotkey =
            moduleEntry(bowPacket.add("hotkey"), new MultiKeyBind(), bowPacket.add("enable")).build();

    public final IntRef count = intBuilder(bowPacket.add("count"))
            .defaultValue(1)
            .validator(Configs.intRange(1, 100))
            .build();

    public BowPacket() {
        super("BowPacket");
        INSTANCE = this;
        bindFlag(enable);
        registerListener(Listener.getPreGameTick(), this::onTick);
    }

    public void onTick() {
        if (!enable.get() || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        int n = count.get();
        for (int i = 0; i < n; i++) {
            mc.interactionManager.sendSequencedPacket(mc.world, (s) ->
                    new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, s, mc.player.getYaw(), mc.player.getPitch()));
        }
    }
}
