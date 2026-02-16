package me.skyquiz.recall;

import com.thedeathlycow.vaulted.end.VaultedEnd;
import eu.pb4.polymer.core.api.item.PolymerItemGroupUtils;
import eu.pb4.polymer.core.api.other.SimplePolymerPotion;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.skyquiz.recall.effect.RecallStatusEffect;
import me.skyquiz.recall.effect.InstabilityStatusEffect;
import me.skyquiz.recall.item.ReturnApple;
import me.skyquiz.recall.item.ReturnPotion;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Recall implements ModInitializer {
    public static final String MOD_ID = "recall";
    public static final Logger LOGGER = LoggerFactory.getLogger("Recall");

    // CONFIG VALUES
    public static final double TELEPORT_CHANCE = 0.25;
    public static final int TIME_TO_TP_TICKS = 100;
    public static final int INSTABILITY_TELEPORT_TICK = 1;


    public static final ResourceKey<Item> RETURN_APPLE_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "return_apple"));
    public static final Item RETURN_APPLE = register(new ReturnApple(new Item.Properties().setId(RETURN_APPLE_KEY)), RETURN_APPLE_KEY);

    public static final ResourceKey<Item> RETURN_POTION_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "return_potion"));
    public static final Item RETURN_POTION = register(new ReturnPotion(new Item.Properties().setId(RETURN_POTION_KEY)), RETURN_POTION_KEY);


    public static final Holder<MobEffect> RECALL;
    public static final Holder<MobEffect> INSTABILITY;

    public static final Potion INSTABILITY_POTION;
    public static final Potion STRONG_INSTABILITY_POTION;


    static {
        RECALL = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(MOD_ID, "recall"), new RecallStatusEffect());
        INSTABILITY = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(MOD_ID, "instability"), new InstabilityStatusEffect());
        INSTABILITY_POTION = Registry.register(BuiltInRegistries.POTION, Identifier.fromNamespaceAndPath(MOD_ID, "instability"),
                new SimplePolymerPotion("instability", new MobEffectInstance(Recall.INSTABILITY, 1, 0))
        );
        STRONG_INSTABILITY_POTION = Registry.register(BuiltInRegistries.POTION, Identifier.fromNamespaceAndPath(MOD_ID, "strong_instability"),
                new SimplePolymerPotion("strong_instability", new MobEffectInstance(Recall.INSTABILITY, 1, 1))
        );
    }


    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        boolean valid = PolymerResourcePackUtils.addModAssets(MOD_ID);
        if (valid) LOGGER.info("Added Resources to Polymer");

        Holder<Potion> instability_entry = BuiltInRegistries.POTION.wrapAsHolder(INSTABILITY_POTION);
        Holder<Potion> strong_instability_entry = BuiltInRegistries.POTION.wrapAsHolder(STRONG_INSTABILITY_POTION);

        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder ->
                builder.addMix(
                        // Input potion.
                        Potions.AWKWARD,
                        // Ingredient
                        Items.CHORUS_FRUIT,
                        // Output potion.
                        instability_entry
                ));
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder ->
                builder.addMix(
                        // Input potion.
                        instability_entry,
                        // Ingredient
                        Items.GLOWSTONE_DUST,
                        // Output potion.
                        strong_instability_entry
                ));


        // Register items to custom group
        PolymerItemGroupUtils.registerPolymerItemGroup(Identifier.fromNamespaceAndPath(MOD_ID, "recall"), CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, -1)
                .icon(RETURN_APPLE::getDefaultInstance)
                .title(Component.translatable("itemgroup." + MOD_ID))
                .displayItems(((displayContext, entries) -> {
                    entries.accept(RETURN_APPLE);
                    entries.accept(RETURN_POTION);
                    entries.accept(PotionContents.createItemStack(Items.POTION, instability_entry));
                    entries.accept(PotionContents.createItemStack(Items.SPLASH_POTION, instability_entry));
                    entries.accept(PotionContents.createItemStack(Items.LINGERING_POTION, instability_entry));
                    entries.accept(PotionContents.createItemStack(Items.TIPPED_ARROW, instability_entry));
                    entries.accept(PotionContents.createItemStack(Items.POTION, strong_instability_entry));
                    entries.accept(PotionContents.createItemStack(Items.SPLASH_POTION, strong_instability_entry));
                    entries.accept(PotionContents.createItemStack(Items.LINGERING_POTION, strong_instability_entry));
                    entries.accept(PotionContents.createItemStack(Items.TIPPED_ARROW, strong_instability_entry));
                })).build());

        // Add recall items to Vaulted End vaults, if the mod exists
        if (FabricLoader.getInstance().isModLoaded(VaultedEnd.MOD_ID)) {
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if (key.identifier().equals(Identifier.fromNamespaceAndPath(VaultedEnd.MOD_ID, "vaults/normal/elytra"))) {
                    LootPool.Builder poolBuilder = LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1))
                            .add(LootItem.lootTableItem(RETURN_APPLE))
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 4.0f)).build());
                    tableBuilder.withPool(poolBuilder);
                }
            });

            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if (key.identifier().equals(Identifier.fromNamespaceAndPath(VaultedEnd.MOD_ID, "vaults/ominous/elytra"))) {
                    LootPool.Builder poolBuilder = LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1))
                            .add(LootItem.lootTableItem(RETURN_POTION))
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 2.0f)).build());
                    tableBuilder.withPool(poolBuilder);
                }
            });
        }
    }


    public static Item register(Item item, ResourceKey<Item> registryKey) {
        return Registry.register(BuiltInRegistries.ITEM, registryKey.identifier(), item);
    }
}