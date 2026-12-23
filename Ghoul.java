package com.example.ashghoul;

import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;

/** Состояние игрока. PlayerPersisted переживает смерть и перезаход. */
public final class Ghoul {
    private static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }
    public static boolean is(Player p) { return data(p).getBoolean("ashghoul"); }
    public static void turn(Player p) { data(p).putBoolean("ashghoul", true); }
    public static int essence(Player p) { return data(p).getInt("ashessence"); }
    public static void addEssence(Player p, int n) { data(p).putInt("ashessence", essence(p) + n); }
    public static int stage(Player p) {
        int e = essence(p);
        return e >= 30 ? 3 : e >= 10 ? 2 : 1;
    }
}
