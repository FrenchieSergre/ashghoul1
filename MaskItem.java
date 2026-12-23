package com.example.ashghoul;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;

public class MaskItem extends ArmorItem {
    public MaskItem(Properties p) { super(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET, p); }

    @Override
    public String getArmorTexture(ItemStack stack, Entity e, EquipmentSlot slot, String type) {
        return "ashghoul:textures/models/armor/mask.png";
    }
}
