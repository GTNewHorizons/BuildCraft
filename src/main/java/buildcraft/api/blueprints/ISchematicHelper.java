package buildcraft.api.blueprints;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface ISchematicHelper {

    boolean isEqualItem(ItemStack a, ItemStack b);

    /**
     * @return What the block drops when it is mined with silk touch, or null if silk touch does not affect it.
     */
    ItemStack getSilkTouchDrop(World world, Block block, int meta);
}
