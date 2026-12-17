package cookie.mekanism_ie.common.registry;

import cookie.mekanism_ie.common.MekanismIE;
import cookie.mekanism_ie.common.recipe.machine.OreDoublingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IERecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MekanismIE.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MekanismIE.MODID);

    public static final DeferredHolder<
            RecipeType<?>,
            RecipeType<OreDoublingRecipe>
            > ORE_DOUBLING_TYPE = RECIPE_TYPES.register(
            "ore_doubling",
            () -> RecipeType.simple(
                    ResourceLocation.fromNamespaceAndPath(
                            MekanismIE.MODID,
                            "ore_doubling"
                    )
            )
    );

    public static final DeferredHolder<
            RecipeSerializer<?>,
            RecipeSerializer<OreDoublingRecipe>
            > ORE_DOUBLING_SERIALIZER = RECIPE_SERIALIZERS.register(
            "ore_doubling",
            OreDoublingRecipe.Serializer::new
    );

    private IERecipeTypes() {
    }
}
