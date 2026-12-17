package cookie.mekanism_ie.common.recipe.machine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import cookie.mekanism_ie.common.registry.IERecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record OreDoublingRecipe(
        Ingredient itemInput,
        Map<Integer, Integer> itemCountByMultiplier,
        ItemStack output,
        Map<Integer, OreDoublingChemicalInput> chemicalInputByMultiplier
) implements Recipe<SingleRecipeInput> {

    @Override
    public boolean matches(SingleRecipeInput input, @NotNull Level level) {
        return itemInput.test(input.item());
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SingleRecipeInput input, HolderLookup.@NotNull Provider registries) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return output.copy();
    }

    @Override
    public @NotNull RecipeSerializer<OreDoublingRecipe> getSerializer() {
        return IERecipeTypes.ORE_DOUBLING_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<OreDoublingRecipe> getType() {
        return IERecipeTypes.ORE_DOUBLING_TYPE.get();
    }

    public int getItemCount(int multiplier) {
        return itemCountByMultiplier.getOrDefault(multiplier, 1);
    }

    public static final class Serializer implements RecipeSerializer<OreDoublingRecipe> {
        public static final MapCodec<OreDoublingRecipe> CODEC =
                RecordCodecBuilder.mapCodec(instance -> instance.group(
                        Ingredient.CODEC.fieldOf("item_input")
                                .forGetter(OreDoublingRecipe::itemInput),
                        Codec.unboundedMap(Codec.INT, Codec.INT)
                                .fieldOf("item_count_by_multiplier")
                                .forGetter(OreDoublingRecipe::itemCountByMultiplier),
                        ItemStack.CODEC.fieldOf("output")
                                .forGetter(OreDoublingRecipe::output),
                        Codec.unboundedMap(
                                Codec.INT,
                                OreDoublingChemicalInput.CODEC
                        ).optionalFieldOf(
                                "chemical_input_by_multiplier",
                                Map.of()
                        ).forGetter(OreDoublingRecipe::chemicalInputByMultiplier)
                ).apply(instance, OreDoublingRecipe::new));

        @Override
        public @NotNull MapCodec<OreDoublingRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, OreDoublingRecipe> streamCodec() {
            throw new UnsupportedOperationException(
                    "Implement synchronization after finalizing the recipe fields"
            );
        }
    }

    public record OreDoublingChemicalInput(
            Map<String, Integer> chemicalCounts
    ) {
        public static final Codec<OreDoublingChemicalInput> CODEC =
                RecordCodecBuilder.create(instance -> instance.group(
                        Codec.unboundedMap(Codec.STRING, Codec.INT)
                                .fieldOf("chemicals")
                                .forGetter(OreDoublingChemicalInput::chemicalCounts)
                ).apply(instance, OreDoublingChemicalInput::new));
    }
}