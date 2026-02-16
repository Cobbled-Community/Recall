package me.skyquiz.recall.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import me.skyquiz.recall.Recall;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.portal.TeleportTransition;


public class RecallStatusEffect extends MobEffect implements PolymerStatusEffect {
    private int timeLeft;
    private boolean active;
    private boolean playedCancelSfx;
    public RecallStatusEffect() {
        super(MobEffectCategory.NEUTRAL, 0xe9b8b3);
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        active = true;
        playedCancelSfx = false;

        if (entity instanceof ServerPlayer player) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, Recall.TIME_TO_TP_TICKS + 60, 1, false, false));
            player.playSound(SoundEvents.PORTAL_TRIGGER, 5, 1);
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        timeLeft = duration;
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel world, LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player) {
            if (!active && !playedCancelSfx) {
                world.playSound(null, entity.blockPosition(), SoundEvents.ALLAY_DEATH, SoundSource.AMBIENT, 1, 3);
                if (player.hasEffect(MobEffects.NAUSEA)) player.removeEffect(MobEffects.NAUSEA);
                playedCancelSfx = true;
            }
        }


        if (getTimeLeft() <= 1) {
            if (entity instanceof ServerPlayer player) {
                RandomSource random = RandomSource.create();
                Recall.LOGGER.info(String.valueOf(active));
                if (!active) {
                    player.playSound(SoundEvents.ALLAY_DEATH, 1, 3);
                    return true;
                }

                if (amplifier < 1 && random.nextDouble() >= Recall.TELEPORT_CHANCE) {
                    new TeleportRandomlyConsumeEffect(20).apply(world, null, entity);
                    return true;
                }

                TeleportTransition target = player.findRespawnPositionAndUseSpawnBlock(true, TeleportTransition.DO_NOTHING);

                player.fallDistance = 0;
                player.teleport(target);
                world.broadcastEntityEvent(player, (byte) 46);
            }
        }

        return true;
    }

    @Override
    public void onMobHurt(ServerLevel world, LivingEntity entity, int amplifier, DamageSource source, float amount) {
        if (entity.hasEffect(Recall.RECALL)) active = false;
    }

    public int getTimeLeft() {
        return timeLeft;
    }
}
