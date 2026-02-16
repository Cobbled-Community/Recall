package me.skyquiz.recall.item;

import eu.pb4.polymer.core.api.item.SimplePolymerItem;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.skyquiz.recall.Recall;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import xyz.nucleoid.packettweaker.PacketContext;

import static net.minecraft.world.item.Items.GLASS_BOTTLE;

public class ReturnPotion extends SimplePolymerItem {
    private static final FoodProperties RETURN_POTION_COMPONENT = new FoodProperties.Builder()
            .alwaysEdible()
            .build();

    private static final Consumable RETURN_POTION_CONSUMABLE_COMPONENT = Consumable.builder()
            .hasConsumeParticles(false)
            .sound(SoundEvents.HONEY_DRINK)
            .build();

    public ReturnPotion(net.minecraft.world.item.Item.Properties settings) {
        super(settings
                .stacksTo(16)
                .food(RETURN_POTION_COMPONENT, RETURN_POTION_CONSUMABLE_COMPONENT)
                .rarity(Rarity.EPIC)
                .usingConvertsTo(GLASS_BOTTLE));
    }

    @Override
    public Item getPolymerItem(ItemStack itemStack, PacketContext context) {
        return Items.HONEY_BOTTLE;
    }

    @Override
    public Identifier getPolymerItemModel(ItemStack stack, PacketContext context) {
        return PolymerResourcePackUtils.hasMainPack(context) ? super.getPolymerItemModel(stack, context) : null;
    }

    @Override
    public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        super.onUseTick(world, user, stack, remainingUseTicks);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        if (user instanceof ServerPlayer player) {
            player.addEffect(new MobEffectInstance(Recall.RECALL, Recall.TIME_TO_TP_TICKS, 1));
        }
        return super.finishUsingItem(stack, world, user);
    }
}
