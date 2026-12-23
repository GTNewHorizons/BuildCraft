package buildcraft.core.blueprints;

import java.lang.reflect.Method;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import buildcraft.api.blueprints.ISchematicHelper;
import buildcraft.api.core.BCLog;
import buildcraft.core.lib.inventory.StackHelper;
import cpw.mods.fml.relauncher.ReflectionHelper;

public final class SchematicHelper implements ISchematicHelper {

    public static final SchematicHelper INSTANCE = new SchematicHelper();

    private static final Method CREATE_STACKED_BLOCK = ReflectionHelper
            .findMethod(Block.class, null, new String[] { "createStackedBlock", "func_149644_j" }, int.class);

    private SchematicHelper() {}

    @Override
    public boolean isEqualItem(ItemStack a, ItemStack b) {
        return StackHelper.isEqualItem(a, b);
    }

    @Override
    public ItemStack getSilkTouchDrop(World world, Block block, int meta) {
        try {
            return block.canSilkHarvest(world, null, 0, 0, 0, meta)
                    ? (ItemStack) CREATE_STACKED_BLOCK.invoke(block, meta)
                    : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            BCLog.logger.warn("Could not get the silk touch drop of " + block + ":" + meta, e);
            return null;
        }
    }
}
