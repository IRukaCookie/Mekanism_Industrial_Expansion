package cookie.mekanism_ie.common.recipe.machine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import cookie.mekanism_ie.common.registry.IERecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public record OreDoublingRecipe(
        Ingredient itemInput,
        Map<Integer, Integer> itemCountByMultiplier,
        ItemStack output,
        ItemStack secondaryOutput,
        float secondaryOutputChance,
        Map<Integer, Map<String, Integer>> chemicalInputByMultiplier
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

    public Map<String, Integer> getChemicalInput(int multiplier) {
        return chemicalInputByMultiplier.getOrDefault(multiplier, Map.of());
    }

    public static final class Serializer implements RecipeSerializer<OreDoublingRecipe> {
        private static final Codec<Map<String, Integer>> CHEMICAL_COUNTS_CODEC =
                Codec.unboundedMap(Codec.STRING, Codec.INT);

        private static final StreamCodec<RegistryFriendlyByteBuf, Map<Integer, Integer>>
                ITEM_COUNTS_STREAM_CODEC = ByteBufCodecs.map(
                HashMap::new,
                ByteBufCodecs.VAR_INT,
                ByteBufCodecs.VAR_INT
        );

        private static final StreamCodec<RegistryFriendlyByteBuf, Map<String, Integer>>
                CHEMICAL_COUNTS_STREAM_CODEC = ByteBufCodecs.map(
                HashMap::new,
                ByteBufCodecs.STRING_UTF8,
                ByteBufCodecs.VAR_INT
        );

        private static final StreamCodec<
                RegistryFriendlyByteBuf,
                Map<Integer, Map<String, Integer>>
                > CHEMICAL_INPUT_STREAM_CODEC = ByteBufCodecs.map(
                HashMap::new,
                ByteBufCodecs.VAR_INT,
                CHEMICAL_COUNTS_STREAM_CODEC
        );

        public static final MapCodec<OreDoublingRecipe> CODEC =
                RecordCodecBuilder.mapCodec(instance -> instance.group(
                        Ingredient.CODEC.fieldOf("item_input")
                                .forGetter(OreDoublingRecipe::itemInput),
                        Codec.unboundedMap(Codec.INT, Codec.INT)
                                .fieldOf("item_count_by_multiplier")
                                .forGetter(OreDoublingRecipe::itemCountByMultiplier),
                        ItemStack.CODEC.fieldOf("output")
                                .forGetter(OreDoublingRecipe::output),
                        ItemStack.CODEC.optionalFieldOf("secondary_output", ItemStack.EMPTY)
                                .forGetter(OreDoublingRecipe::secondaryOutput),
                        Codec.floatRange(0F, 1F)
                                .optionalFieldOf("secondary_output_chance", 0F)
                                .forGetter(OreDoublingRecipe::secondaryOutputChance),
                        Codec.unboundedMap(Codec.INT, CHEMICAL_COUNTS_CODEC)
                                .optionalFieldOf(
                                        "chemical_input_by_multiplier",
                                        Map.of()
                                ).forGetter(OreDoublingRecipe::chemicalInputByMultiplier)
                ).apply(instance, OreDoublingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, OreDoublingRecipe>
                STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC,
                OreDoublingRecipe::itemInput,
                ITEM_COUNTS_STREAM_CODEC,
                OreDoublingRecipe::itemCountByMultiplier,
                ItemStack.STREAM_CODEC,
                OreDoublingRecipe::output,
                ItemStack.STREAM_CODEC,
                OreDoublingRecipe::secondaryOutput,
                ByteBufCodecs.FLOAT,
                OreDoublingRecipe::secondaryOutputChance,
                CHEMICAL_INPUT_STREAM_CODEC,
                OreDoublingRecipe::chemicalInputByMultiplier,
                OreDoublingRecipe::new
        );

        @Override
        public @NotNull MapCodec<OreDoublingRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, OreDoublingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}