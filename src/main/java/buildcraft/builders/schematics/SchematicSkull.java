/**
 * Copyright (c) 2011-2017, SpaceToad and the BuildCraft Team http://www.mod-buildcraft.com
 * <p/>
 * BuildCraft is distributed under the terms of the Minecraft Mod Public License 1.0, or MMPL. Please check the contents
 * of the license located in http://www.mod-buildcraft.com/MMPL-1.0.txt
 */
package buildcraft.builders.schematics;

import java.util.LinkedList;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;

import buildcraft.api.blueprints.IBuilderContext;
import buildcraft.api.blueprints.MappingRegistry;
import buildcraft.api.blueprints.SchematicTile;

public class SchematicSkull extends SchematicTile {

    @Override
    protected void copySettings(NBTTagCompound source, NBTTagCompound target) {
        target.setByte("SkullType", source.getByte("SkullType"));
        target.setByte("Rot", source.getByte("Rot"));
    }

    @Override
    public void getRequirementsForPlacement(IBuilderContext context, LinkedList<ItemStack> requirements) {
        requirements.add(new ItemStack(Items.skull, 1, tileNBT.getByte("SkullType")));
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
    public void placeInWorld(IBuilderContext context, int x, int y, int z, LinkedList<ItemStack> stacks) {
        super.placeInWorld(context, x, y, z, stacks);

        TileEntity tile = context.world().getTileEntity(x, y, z);
        if (tile instanceof TileEntitySkull) {
            ((TileEntitySkull) tile).func_152107_a(tileNBT.getByte("SkullType"));
            ((TileEntitySkull) tile).func_145903_a(tileNBT.getByte("Rot"));
            context.world().markBlockForUpdate(x, y, z);
        }
    }

    @Override
    public void rotateLeft(IBuilderContext context) {
        int rot = tileNBT.getByte("Rot");

        rot = (rot + 4) % 16;

        tileNBT.setByte("Rot", (byte) rot);
    }
}
