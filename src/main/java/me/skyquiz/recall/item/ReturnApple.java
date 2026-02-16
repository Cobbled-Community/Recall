package me.skyquiz.recall.item;

import eu.pb4.polymer.core.api.item.SimplePolymerItem;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.skyquiz.recall.Recall;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import xyz.nucleoid.packettweaker.PacketContext;

public class ReturnApple extends SimplePolymerItem {
    private static final FoodProperties RETURN_APPLE_COMPONENT = new FoodProperties.Builder()
            .alwaysEdible()
            .nutrition(4)
            .saturationModifier(0.3f)
            .build();

    private static final Consumable RETURN_APPLE_CONSUMABLE_COMPONENT = Consumable.builder()
            .hasConsumeParticles(true)
            .sound(SoundEvents.GENERIC_EAT)
            .build();



    public ReturnApple(net.minecraft.world.item.Item.Properties settings) {
        super(settings
                .food(RETURN_APPLE_COMPONENT, RETURN_APPLE_CONSUMABLE_COMPONENT)
                .rarity(Rarity.RARE)
        );
    }


    @Override
    public Item getPolymerItem(ItemStack itemStack, PacketContext context) {
        return Items.APPLE;
    }

    @Override
    public Identifier getPolymerItemModel(ItemStack stack, PacketContext context) {
        return PolymerResourcePackUtils.hasMainPack(context) ? super.getPolymerItemModel(stack, context) : null;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        if (user instanceof ServerPlayer player) {
            player.addEffect(new MobEffectInstance(Recall.RECALL, Recall.TIME_TO_TP_TICKS, 0));
        }
        return super.finishUsingItem(stack, world, user);
    }
}
