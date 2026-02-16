package me.skyquiz.recall;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class RecallRecipeProvider extends FabricRecipeProvider {
    public RecallRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider wrapperLookup, RecipeOutput recipeExporter) {
        return new RecipeProvider(wrapperLookup, recipeExporter) {
            @Override
            public void buildRecipes() {
                HolderLookup.RegistryLookup<Item> itemLookup = registries.lookupOrThrow(Registries.ITEM);

                ShapedRecipeBuilder.shaped(itemLookup, RecipeCategory.BREWING, Recall.RETURN_APPLE, 1)
                        .pattern("xxx")
                        .pattern("xox")
                        .pattern("xxx")

                        .define('x', Items.CHORUS_FRUIT)
                        .define('o', Items.APPLE)
                        .group("multi_bench")
                        .unlockedBy(getHasName(Items.CHORUS_FRUIT), has(Items.CHORUS_FRUIT))
                        .save(recipeExporter);

                ShapedRecipeBuilder.shaped(itemLookup, RecipeCategory.BREWING, Recall.RETURN_POTION, 1)
                        .pattern(" x ")
                        .pattern("xox")
                        .pattern(" x ")

                        .define('x', Recall.RETURN_APPLE)
                        .define('o', Items.DRAGON_BREATH)
                        .group("multi_bench")
                        .unlockedBy(getHasName(Recall.RETURN_APPLE), has(Recall.RETURN_APPLE))
                        .save(recipeExporter);


            }
        };
    }

    @Override
    public String getName() {
        return "RecallRecipeProvider";
    }
}
