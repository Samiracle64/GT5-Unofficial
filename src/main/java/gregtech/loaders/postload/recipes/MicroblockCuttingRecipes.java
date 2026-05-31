package gregtech.loaders.postload.recipes;

import static gregtech.api.recipe.RecipeMaps.microblockCutterRecipes;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import java.lang.reflect.Method;

import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Mods;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTLog;
import gregtech.api.util.GTUtility;

public class MicroblockCuttingRecipes implements Runnable {

    private static final MicroblockCut[] CUTS = new MicroblockCut[] { new MicroblockCut(1, 0, 4, 2), // Slab
        new MicroblockCut(2, 0, 2, 4), // Panel
        new MicroblockCut(3, 0, 1, 8), // Cover
        new MicroblockCut(4, 1, 4, 2), // Hollow Slab
        new MicroblockCut(5, 1, 2, 4), // Hollow Panel
        new MicroblockCut(6, 1, 1, 8), // Hollow Cover
        new MicroblockCut(7, 3, 4, 4), // Pillar
        new MicroblockCut(8, 3, 2, 8), // Post
        new MicroblockCut(9, 3, 1, 16), // Strip
        new MicroblockCut(10, 2, 4, 8), // Notch
        new MicroblockCut(11, 2, 2, 16), // Corner
        new MicroblockCut(12, 2, 1, 32) // Nook
    };

    @Override
    public void run() {
        if (!Mods.ForgeMicroblocks.isModLoaded()) return;

        try {
            Class<?> registryClass = Class.forName("codechicken.microblock.MicroMaterialRegistry");
            Class<?> recipeClass = Class.forName("codechicken.microblock.MicroRecipe");
            Method getIdMap = registryClass.getMethod("getIdMap");
            Method create = recipeClass.getMethod("create", int.class, int.class, int.class, int.class);
            Method first = Class.forName("scala.Tuple2")
                .getMethod("_1");
            Method second = Class.forName("scala.Tuple2")
                .getMethod("_2");
            Method getItem = Class.forName("codechicken.microblock.MicroMaterialRegistry$IMicroMaterial")
                .getMethod("getItem");

            Object[] entries = (Object[]) getIdMap.invoke(null);
            for (int materialId = 0; materialId < entries.length; materialId++) {
                Object entry = entries[materialId];
                if (entry == null || first.invoke(entry) == null) continue;

                Object material = second.invoke(entry);
                if (material == null) continue;

                ItemStack input = (ItemStack) getItem.invoke(material);
                if (input == null || input.getItem() == null) continue;
                input = input.copy();
                input.stackSize = 1;

                for (MicroblockCut cut : CUTS) {
                    ItemStack output = (ItemStack) create.invoke(null, cut.count, cut.microClass, cut.size, materialId);
                    if (output == null || output.getItem() == null) continue;

                    GTValues.RA.stdBuilder()
                        .itemInputs(input.copy(), GTUtility.getIntegratedCircuit(cut.circuit))
                        .itemOutputs(output)
                        .duration((cut.microClass == 0 ? 4 : 6) * SECONDS)
                        .eut(TierEU.RECIPE_LV)
                        .addTo(microblockCutterRecipes);
                }
            }
        } catch (ReflectiveOperationException | ClassCastException e) {
            GTLog.err.println("Failed to register Forge Microblock cutting recipes");
            e.printStackTrace(GTLog.err);
        }
    }

    private static final class MicroblockCut {

        private final int circuit;
        private final int microClass;
        private final int size;
        private final int count;

        private MicroblockCut(int circuit, int microClass, int size, int count) {
            this.circuit = circuit;
            this.microClass = microClass;
            this.size = size;
            this.count = count;
        }
    }
}
