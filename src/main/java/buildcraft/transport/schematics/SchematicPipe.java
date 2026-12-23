/**
 * Copyright (c) 2011-2017, SpaceToad and the BuildCraft Team http://www.mod-buildcraft.com
 * <p/>
 * BuildCraft is distributed under the terms of the Minecraft Mod Public License 1.0, or MMPL. Please check the contents
 * of the license located in http://www.mod-buildcraft.com/MMPL-1.0.txt
 */
package buildcraft.transport.schematics;

import java.util.LinkedList;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import buildcraft.api.blueprints.IBuilderContext;
import buildcraft.api.blueprints.MappingNotFoundException;
import buildcraft.api.blueprints.MappingRegistry;
import buildcraft.api.blueprints.SchematicTile;
import buildcraft.transport.BlockGenericPipe;
import buildcraft.transport.ItemPipe;
import buildcraft.transport.Pipe;

public class SchematicPipe extends SchematicTile {

    private Item getPipeItem() {
        return Item.getItemById(tileNBT.getInteger("pipeId"));
    }

    @Override
    protected void copySettings(NBTTagCompound source, NBTTagCompound target) {
        if (source.hasKey("pipeId")) {
            target.setInteger("pipeId", source.getInteger("pipeId"));
        }
    }

    @Override
    public boolean doNotBuild() {
        return !(getPipeItem() instanceof ItemPipe);
    }

    @Override
    public void getRequirementsForPlacement(IBuilderContext context, LinkedList<ItemStack> requirements) {
        requirements.add(new ItemStack(getPipeItem()));
    }

    @Override
    public void storeRequirements(IBuilderContext context, int x, int y, int z) {
        // cancel requirements reading
    }

    @Override
    protected void readRequirementsFromNBT(NBTTagCompound nbt, MappingRegistry registry) {
        // The requirements only depend on the type
    }

    @Override
    public boolean isAlreadyBuilt(IBuilderContext context, int x, int y, int z) {
        Pipe<?> pipe = BlockGenericPipe.getPipe(context.world(), x, y, z);

        return BlockGenericPipe.isValid(pipe) && pipe.item == getPipeItem();
    }

    @Override
    public void rotateLeft(IBuilderContext context) {
        Item pipeItem = getPipeItem();

        if (BptPipeExtension.contains(pipeItem)) {
            BptPipeExtension.get(pipeItem).rotateLeft(this, context);
        }
    }

    @Override
    public void placeInWorld(IBuilderContext context, int x, int y, int z, LinkedList<ItemStack> stacks) {
        tileNBT.setInteger("x", x);
        tileNBT.setInteger("y", y);
        tileNBT.setInteger("z", z);

        context.world().setBlock(x, y, z, block, meta, 3);

        TileEntity tile = context.world().getTileEntity(x, y, z);
        tile.readFromNBT(tileNBT);
    }

    @Override
    public void postProcessing(IBuilderContext context, int x, int y, int z) {
        Item pipeItem = getPipeItem();

        if (BptPipeExtension.contains(pipeItem)) {
            BptPipeExtension.get(pipeItem).postProcessing(this, context);
        }
    }

    @Override
    public BuildingStage getBuildStage() {
        return BuildingStage.STANDALONE;
    }

    @Override
    public void idsToBlueprint(MappingRegistry registry) {
        if (tileNBT.hasKey("pipeId")) {
            Item item = Item.getItemById(tileNBT.getInteger("pipeId"));

            tileNBT.setInteger("pipeId", registry.getIdForItem(item));
        }
    }

    @Override
    public void idsToWorld(MappingRegistry registry) {
        if (tileNBT.hasKey("pipeId")) {
            try {
                Item item = registry.getItemForId(tileNBT.getInteger("pipeId"));

                tileNBT.setInteger("pipeId", Item.getIdFromItem(item));
            } catch (MappingNotFoundException e) {
                tileNBT.removeTag("pipeId");
            }
        }
    }
}
