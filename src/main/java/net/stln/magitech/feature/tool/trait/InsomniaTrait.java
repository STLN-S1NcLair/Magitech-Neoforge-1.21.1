package net.stln.magitech.feature.tool.trait;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.stln.magitech.Magitech;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.stln.magitech.data.DataAttachmentInit;
import net.stln.magitech.feature.tool.property.ToolProperties;
import net.stln.magitech.feature.tool.property.ToolPropertyCategory;
import net.stln.magitech.feature.tool.property.modifier.RationalToolPropertyModifier;
import net.stln.magitech.feature.tool.property.modifier.ToolPropertyModifier;

import java.awt.*;
import java.util.List;

@EventBusSubscriber(modid = Magitech.MOD_ID)
public class InsomniaTrait extends Trait {

    @Override
    public List<ToolPropertyModifier> modifyProperty(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties) {
        List<ToolPropertyModifier> list = super.modifyProperty(player, level, stack, traitLevel, properties);
        float value = 0.20F * traitLevel;
        list.add(new RationalToolPropertyModifier(ToolPropertyCategory.RANGE, value));
        if (!effectEnabled(player, level, stack, traitLevel, properties)) {
            for (ToolPropertyModifier modifier : list) {
                modifier.setEnabled(false);
            }
        }
        return list;
    }

    @Override
    public void modifyAttribute(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, List<ItemAttributeModifiers.Entry> entries) {
        if (effectEnabled(player, level, stack, traitLevel, properties)) {
            entries.add(new ItemAttributeModifiers.Entry(Attributes.GRAVITY, new AttributeModifier(Magitech.id("insomnia_gravity"), -0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND));
        }
    }

    @Override
    public boolean effectEnabled(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties) {
        return isInsomniaTime(player);
    }

    private static boolean isInsomniaTime(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return serverPlayer.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)) > 72000;
        }
        return player.getData(DataAttachmentInit.INSOMNIA_ACTIVE);
    }

    @SubscribeEvent
    public static void syncInsomniaState(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            boolean active = isInsomniaTime(player);
            if (player.getData(DataAttachmentInit.INSOMNIA_ACTIVE) != active) {
                player.setData(DataAttachmentInit.INSOMNIA_ACTIVE, active);
            }
        }
    }

    @Override
    public Color getColor() {
        return new Color(0XD2D69E);
    }

    @Override
    public Color getPrimary() {
        return new Color(0XFBE4FF);
    }

    @Override
    public Color getSecondary() {
        return new Color(0XFFED92);
    }

    @Override
    public ResourceLocation getKey() {
        return Magitech.id("insomnia");
    }
}
