package me.skyquiz.recall.effect;

import com.jamieswhiteshirt.rtree3i.Box;
import com.jamieswhiteshirt.rtree3i.Selection;
import draylar.goml.GetOffMyLawn;
import draylar.goml.api.*;
import draylar.goml.registry.GOMLBlocks;
import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import com.jamieswhiteshirt.rtree3i.Entry;
import me.skyquiz.recall.Recall;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public class InstabilityStatusEffect extends InstantenousMobEffect implements PolymerStatusEffect {
    public InstabilityStatusEffect() {
        super(MobEffectCategory.HARMFUL, 0xB438FF);
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % Recall.INSTABILITY_TELEPORT_TICK == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel world, LivingEntity target, int amplifier) {
        LivingEntity attacker = target.getLastHurtByMob();
        boolean permitted = canEntityTeleport(world, target, attacker);

        if (permitted) {
            teleportEntitySafely(20 + 10 * (amplifier + 1), world, target, attacker);
        } else {
            world.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.AMBIENT);
        }
        return true;
    }

    @Override
    public void applyInstantenousEffect(ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, LivingEntity target, int amplifier, double proximity) {
        if (attacker == null) return;
        if (!(attacker instanceof LivingEntity)) return;

        boolean permitted = canEntityTeleport(world, target, (LivingEntity) attacker);

        if (permitted) {
            teleportEntitySafely(20 + 10 * (amplifier + 1), world, target, (LivingEntity) attacker);
        } else {
            world.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.AMBIENT);
        }
    }

    private boolean canEntityTeleport(ServerLevel world, LivingEntity target, LivingEntity attacker) {
        AtomicBoolean permitted = new AtomicBoolean(false);
        // test if goml is on server
        if (FabricLoader.getInstance().isModLoaded("goml")) {
            var claimOdds = ClaimUtils.getClaimsAt(world, target.blockPosition());
            if (claimOdds.isEmpty()) { // Not within claim
                permitted.set(true);
            } else { // Within Claim
                var testedClaim = claimOdds.filter((Entry<ClaimBox, Claim> claim) -> { // Test for specific claim hit was in
                    BlockPos pos = target.blockPosition();
                    Box checkBox = Box.create(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
                    return claim.getKey().toBox().intersectionVolume(checkBox) == 1;
                });

                // assume tested claim is one
                testedClaim.forEach((claimBoxClaimEntry -> {
                    Claim claim = claimBoxClaimEntry.getValue();
                    Set<UUID> owners = claim.getOwners();
                    Set<UUID> trustedPlayers = claim.getTrusted();

                    if (attacker instanceof Player) { // Attacker is player
                        if (owners.contains(attacker.getUUID()) || trustedPlayers.contains(attacker.getUUID())) { // attacker is owner or trusted
                            permitted.set(true);
                            return;
                        }
                        if (target instanceof Player) { // target is player
                            if (attacker.getUUID().equals(target.getUUID())) { // self-cast
                                permitted.set(true);
                                return;
                            }
                            if (claim.hasAugment(GOMLBlocks.PVP_ARENA.getFirst())) { // claim has pvp-arena
                                switch (claim.getData(GOMLBlocks.PVP_ARENA.getFirst().key)) {
                                    case EVERYONE -> permitted.set(true);
                                    case DISABLED -> permitted.set(false);
                                    case TRUSTED ->
                                            permitted.set(claim.hasPermission((Player) attacker) && claim.hasPermission((Player) target));
                                    case UNTRUSTED ->
                                            permitted.set(!claim.hasPermission((Player) attacker) && !claim.hasPermission((Player) target));
                                    case null, default -> throw new MatchException(null, null);
                                }
                            } else { // claim does not have pvp arena
                                permitted.set(GetOffMyLawn.CONFIG.enablePvPinClaims);
                            }
                        } else { // target is non-player (animal, armor stand, etc...)
                            permitted.set(false);
                        }
                    } else { // Attacker is non-player (probably dispensers or witches, if one will choose to be evil)
                        permitted.set(true);
                    }
                }));
            }
            return permitted.get();
        }
        return true;
    }

    private void teleportEntitySafely(float diameter, Level world, LivingEntity target, LivingEntity source) {
        boolean bl = false;

        for(int i = 0; i < 16; ++i) {
            double d = target.getX() + (target.getRandom().nextDouble() - (double)0.5F) * (double) diameter;
            double e = Mth.clamp(target.getY() + (target.getRandom().nextDouble() - (double)0.5F) * (double) diameter, world.getMinY(), world.getMinY() + ((ServerLevel)world).getLogicalHeight() - 1);
            double f = target.getZ() + (target.getRandom().nextDouble() - (double)0.5F) * (double) diameter;
            if (target.isPassenger()) {
                target.stopRiding();
            }

            Vec3 vec3d = target.blockPosition().getCenter();

//            Selection<Entry<ClaimBox, Claim>> interactingClaimsOriginal = ClaimUtils.getClaimsAt(world, source.getBlockPos());
//            if (interactingClaimsOriginal.isNotEmpty()) {
//                if ((!ClaimUtils.canDamageEntity(world, target, world.getDamageSources().mobAttack(source)))) {
//                    continue;
//                }
//            }


            if (FabricLoader.getInstance().isModLoaded("goml")) {
                Selection<Entry<ClaimBox, Claim>> interactingClaims = ClaimUtils.getClaimsAt(world, new BlockPos((int) d, (int) e, (int) f));
                if (interactingClaims.isNotEmpty()) {
                    if ((!ClaimUtils.canDamageEntity(world, target, world.damageSources().mobAttack(source)))) {
                        continue;
                    }
                }
            }

            if (target.randomTeleport(d, e, f, true)) {
                world.gameEvent(GameEvent.TELEPORT, vec3d, GameEvent.Context.of(target));
                SoundSource soundCategory;
                SoundEvent soundEvent;
                if (target instanceof Fox) {
                    soundEvent = SoundEvents.FOX_TELEPORT;
                    soundCategory = SoundSource.NEUTRAL;
                } else {
                    soundEvent = SoundEvents.CHORUS_FRUIT_TELEPORT;
                    soundCategory = SoundSource.PLAYERS;
                }

                world.playSound(null, target.getX(), target.getY(), target.getZ(), soundEvent, soundCategory);
                target.resetFallDistance();
                bl = true;
                break;
            }
        }

        if (bl && target instanceof Player playerEntity) {
            playerEntity.resetCurrentImpulseContext();
        }
        // return bl
    }
}
