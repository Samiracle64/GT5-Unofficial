package gregtech.common.tileentities.machines.multi;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Materials;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.pollution.PollutionConfig;

public class MTEIndustrialMicroblockCutter extends MTEExtendedPowerMultiBlockBase<MTEIndustrialMicroblockCutter>
    implements ISurvivalConstructable {

    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static final int OFFSET_X = 1;
    private static final int OFFSET_Y = 1;
    private static final int OFFSET_Z = 0;
    private static IStructureDefinition<MTEIndustrialMicroblockCutter> STRUCTURE_DEFINITION = null;

    private int casingAmount;

    public MTEIndustrialMicroblockCutter(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
    }

    public MTEIndustrialMicroblockCutter(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new MTEIndustrialMicroblockCutter(this.mName);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder().addMachineType("Forge Microblock Cutter")
            .addInfo("Cuts registered Forge Microblock materials directly from full blocks")
            .addInfo(
                "Programmed circuit selects slab, panel, cover, hollow, strip, post, pillar, nook, corner, or notch")
            .addInfo("Processes microblock cutting recipes in parallel")
            .addPollutionAmount(getPollutionPerSecond(null))
            .beginStructureBlock(3, 3, 3, false)
            .addController("Front center")
            .addCasingInfoMin("Sturdy Printer Casing", 10, false)
            .addCasingInfoExactly("Steel Frame Box", 4, false)
            .addInputBus("Any Sturdy Printer Casing", 1)
            .addOutputBus("Any Sturdy Printer Casing", 1)
            .addEnergyHatch("Any Sturdy Printer Casing", 1)
            .addMaintenanceHatch("Any Sturdy Printer Casing", 1)
            .addStructureAuthors(EnumChatFormatting.LIGHT_PURPLE + "Sami2EaCOS")
            .toolTipFinisher();
    }

    @Override
    public IStructureDefinition<MTEIndustrialMicroblockCutter> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<MTEIndustrialMicroblockCutter>builder()
                .addShape(
                    STRUCTURE_PIECE_MAIN,
                    new String[][] { { "FCF", "C~C", "FCF" }, { "CCC", "C C", "CCC" }, { "FCF", "CCC", "FCF" } })
                .addElement('F', ofFrame(Materials.Steel))
                .addElement(
                    'C',
                    buildHatchAdder(MTEIndustrialMicroblockCutter.class)
                        .atLeast(InputBus, OutputBus, Maintenance, Energy)
                        .casingIndex(Casings.SturdyPrinterCasing.textureId)
                        .hint(1)
                        .buildAndChain(onElementPass(x -> ++x.casingAmount, Casings.SturdyPrinterCasing.asElement())))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, OFFSET_X, OFFSET_Y, OFFSET_Z);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            OFFSET_X,
            OFFSET_Y,
            OFFSET_Z,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        casingAmount = 0;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, OFFSET_X, OFFSET_Y, OFFSET_Z, errors)) return;
        checkCasingMin(errors, casingAmount, 10);
        checkHasInputBus(errors);
        checkHasOutputBus(errors);
        checkHasEnergyHatch(errors);
        checkHasMaintenanceHatch(errors);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity aBaseMetaTileEntity, ForgeDirection side, ForgeDirection aFacing,
        int colorIndex, boolean aActive, boolean redstoneLevel) {
        if (side == aFacing) {
            return new ITexture[] { Casings.SturdyPrinterCasing.getCasingTexture(), TextureFactory.builder()
                .addIcon(
                    Textures.BlockIcons.customOptional(
                        aActive ? "basicmachines/microblockcutter/OVERLAY_FRONT_ACTIVE"
                            : "basicmachines/microblockcutter/OVERLAY_FRONT"))
                .extFacing()
                .build() };
        }
        return new ITexture[] { Casings.SturdyPrinterCasing.getCasingTexture() };
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.microblockCutterRecipes;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic().setSpeedBonus(0.25F)
            .setEuModifier(0.75F)
            .setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    public int getPollutionPerSecond(ItemStack aStack) {
        return PollutionConfig.pollutionPerSecondMultiIndustrialCuttingMachine;
    }

    @Override
    public int getRecipeCatalystPriority() {
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected @NotNull SoundResource getActivitySoundLoop() {
        return SoundResource.GT_MACHINES_CUTTING_MACHINE_LOOP;
    }
}
