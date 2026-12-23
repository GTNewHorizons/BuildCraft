/**
 * Copyright (c) 2011-2017, SpaceToad and the BuildCraft Team http://www.mod-buildcraft.com
 *
 * The BuildCraft API is distributed under the terms of the MIT License. Please check the contents of the license, which
 * should be located as "LICENSE.API" in the BuildCraft source code distribution.
 */
package buildcraft.api.blueprints;

import java.util.LinkedList;
import java.util.Random;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/**
 * Places a block with a tile entity. The tile entity starts out empty, its contents and settings are not copied.
 */
public class SchematicTile extends SchematicBlock {

    /**
     * The settings chosen by {@link #copySettings}. Only schematics that need them to place the block use them.
     */
    public NBTTagCompound tileNBT = new NBTTagCompound();

    /**
     * Copies the settings this schematic applies when it places the block. Must not copy anything that contains items,
     * fluids or energy.
     *
     * @param source The data of the recorded tile entity. It can come from an edited blueprint.
     */
    protected void copySettings(NBTTagCompound source, NBTTagCompound target) {}

    public void onNBTLoaded() {}

    @Override
    public void initializeFromObjectAt(IBuilderContext context, int x, int y, int z) {
        super.initializeFromObjectAt(context, x, y, z);

        if (block.hasTileEntity(meta)) {
            TileEntity tile = context.world().getTileEntity(x, y, z);
            NBTTagCompound source = new NBTTagCompound();

            if (tile != null) {
                tile.writeToNBT(source);
            }

            tileNBT = new NBTTagCompound();
            // Schematics of other mods expect the id to be present here
            tileNBT.setString("id", source.getString("id"));
            copySettings((NBTTagCompound) source.copy(), tileNBT);
            onNBTLoaded();
        }
    }

    /**
     * Requires the block without its contents.
     */
    @Override
    public void getRequirementsForPlacement(IBuilderContext context, LinkedList<ItemStack> requirements) {
        if (block != null) {
            ItemStack stack = getStoredBlock();
            requirements.add(stack != null ? stack : new ItemStack(block, 1, block.damageDropped(meta)));
        }
    }

    /**
     * Blocks that keep their type in the tile entity cannot be placed without its data.
     */
    @Override
    public boolean doNotUse() {
        return super.doNotUse() || storedRequirements.length != 0 && getStoredBlock() == null;
    }

    /**
     * @return The stored requirement that is the plain block, or null if there is none.
     */
    private ItemStack getStoredBlock() {
        Item blockItem = Item.getItemFromBlock(block);
        Item droppedItem = block.getItemDropped(meta, new Random(), 0);

        for (ItemStack stack : storedRequirements) {
            int damage = stack.getItemDamage();
            if ((stack.getItem() == blockItem || stack.getItem() == droppedItem) && !stack.hasTagCompound()
                    && (damage == meta || damage == block.damageDropped(meta))) {
                return new ItemStack(stack.getItem(), 1, damage);
            }
        }
        return null;
    }

    @Override
    public void writeSchematicToNBT(NBTTagCompound nbt, MappingRegistry registry) {
        super.writeSchematicToNBT(nbt, registry);

        NBTTagCompound settings = new NBTTagCompound();
        copySettings(tileNBT, settings);
        nbt.setTag("blockCpt", settings);
    }

    @Override
    public void readSchematicFromNBT(NBTTagCompound nbt, MappingRegistry registry) {
        super.readSchematicFromNBT(nbt, registry);

        tileNBT = new NBTTagCompound();
        copySettings(nbt.getCompoundTag("blockCpt"), tileNBT);
        onNBTLoaded();
    }

    @Override
    public int buildTime() {
        return 5;
    }
}
