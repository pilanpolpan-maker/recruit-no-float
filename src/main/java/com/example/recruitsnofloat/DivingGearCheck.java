package com.example.recruitsnofloat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;

public class DivingGearCheck {

    private static final ResourceLocation COPPER_BOOTS = ResourceLocation.fromNamespaceAndPath("create", "copper_diving_boots");
    private static final ResourceLocation NETHERITE_BOOTS = ResourceLocation.fromNamespaceAndPath("create", "netherite_diving_boots");

    private static boolean isItem(ItemStack stack, ResourceLocation id) {
        if (stack.isEmpty()) return false;
        return id.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean hasDivingBoots(LivingEntity entity) {
        if (entity == null) return false;
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        return isItem(feet, COPPER_BOOTS) || isItem(feet, NETHERITE_BOOTS);
    }

    public static <T> T findFieldOfType(Object instance, Class<T> targetType) {
        Class<?> cls = instance.getClass();
        while (cls != null && cls != Object.class) {
            for (Field field : cls.getDeclaredFields()) {
                if (targetType.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        Object val = field.get(instance);
                        if (targetType.isInstance(val)) {
                            return targetType.cast(val);
                        }
                    } catch (IllegalAccessException ignored) {
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }
}
