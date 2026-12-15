package net.stln.magitech.feature.tool.trait;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.item.component.ComponentInit;
import net.stln.magitech.feature.tool.property.ToolProperties;
import net.stln.magitech.feature.tool.property.ToolPropertyCategory;
import net.stln.magitech.feature.tool.property.modifier.RationalToolPropertyModifier;
import net.stln.magitech.feature.tool.property.modifier.ToolPropertyModifier;

import java.awt.*;
import java.util.List;

public class FragileTrait extends Trait {

    @Override
    public List<ToolPropertyModifier> modifyProperty(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties) {
        List<ToolPropertyModifier> mods = super.modifyProperty(player, level, stack, traitLevel, properties);
        float mul = traitLevel;
        float div = 0.5F / traitLevel - 1.0F;
        mods.add(new RationalToolPropertyModifier(ToolPropertyCategory.ATTACK, mul));
        mods.add(new RationalToolPropertyModifier(ToolPropertyCategory.CONTINUITY, mul));
        mods.add(new RationalToolPropertyModifier(ToolPropertyCategory.DURABILITY, div));

        return mods;
    }

    @Override
    public boolean handleDurabilityDamage(ItemStack stack, ServerLevel level, LivingEntity entity, int traitLevel, int amount) {
        if (stack.getDamageValue() + 1 >= stack.getMaxDamage()
                || entity.getRandom().nextFloat() >= Math.min(1.0F, 0.1F * traitLevel)) {
            return false;
        }
        if (EnchantmentHelper.processDurabilityChange(level, stack, amount) > 0) {
            stack.setDamageValue(stack.getMaxDamage() - 1);
            stack.set(ComponentInit.BROKEN_COMPONENT, true);
            level.playSound(null, entity.getOnPos(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    public Color getColor() {
        return new Color(0xC0E8FF);
    }

    @Override
    public ResourceLocation getKey() {
        return Magitech.id("fragile");
    }
}
