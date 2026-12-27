package com.brilliafy.citreforged.mixin;

import com.brilliafy.citreforged.parser.CITRegistry;
import com.brilliafy.citreforged.parser.CITRule;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Locale;

@Mixin(LayerArmorBase.class)
public abstract class LayerArmorBaseMixin {

    @Inject(method = "getArmorResource", at = @At("RETURN"), cancellable = true, remap = false)
    private void citreforged$overrideArmorTexture(Entity entity, ItemStack stack, EntityEquipmentSlot slot, String type,
                                                   CallbackInfoReturnable<ResourceLocation> cir) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        List<CITRule> rules = CITRegistry.getArmorRules(stack.getItem());
        if (rules.isEmpty()) {
            return;
        }
        ResourceLocation original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        String path = original.getPath();
        int slash = path.lastIndexOf('/');
        String fileName = slash >= 0 ? path.substring(slash + 1) : path;
        if (fileName.endsWith(".png")) {
            fileName = fileName.substring(0, fileName.length() - 4);
        }
        String layerKey = fileName.toLowerCase(Locale.ROOT);

        for (int i = 0; i < rules.size(); i++) {
            CITRule rule = rules.get(i);
            ResourceLocation override = rule.getArmorTexture(layerKey);
            if (override != null && rule.matches(stack)) {
                String texPath = override.getPath();
                if (!texPath.startsWith("textures/")) {
                    texPath = "textures/" + texPath;
                }
                if (!texPath.endsWith(".png")) {
                    texPath = texPath + ".png";
                }
                cir.setReturnValue(new ResourceLocation(override.getNamespace(), texPath));
                return;
            }
        }
    }
}
