/**
 * Copyright (c) 2011-2017, SpaceToad and the BuildCraft Team http://www.mod-buildcraft.com
 * <p/>
 * BuildCraft is distributed under the terms of the Minecraft Mod Public License 1.0, or MMPL. Please check the contents
 * of the license located in http://www.mod-buildcraft.com/MMPL-1.0.txt
 */
package buildcraft.core.lib;

import java.lang.ref.WeakReference;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ForgeDirection;

import buildcraft.api.core.SafeTimeTracker;
import buildcraft.core.lib.utils.Utils;

public final class TileBuffer {

    private Block block = null;
    private TileEntity tile;
    private WeakReference<Chunk> chunk = new WeakReference<>(null);

    private final SafeTimeTracker tracker = new SafeTimeTracker(20, 5);
    private final World world;
    private final int x, y, z;
    private final boolean loadUnloaded;

    public TileBuffer(World world, int x, int y, int z, boolean loadUnloaded) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.loadUnloaded = loadUnloaded;

        refresh();
    }

    public void refresh() {
        refresh(loadUnloaded);
    }

    private void refresh(boolean loadChunk) {
        tile = null;
        block = null;
        chunk.clear();

        if (!loadChunk && !world.blockExists(x, y, z)) {
            return;
        }

        chunk = new WeakReference<>(world.getChunkFromBlockCoords(x, z));
        block = world.getBlock(x, y, z);

        if (block != null && block.hasTileEntity(world.getBlockMetadata(x, y, z))) {
            tile = world.getTileEntity(x, y, z);
        }
    }

    public void set(Block block, TileEntity tile) {
        this.block = block;
        this.tile = tile;
        chunk = new WeakReference<>(world.getChunkFromBlockCoords(x, z));
        tracker.markTime(world);
    }

    /**
     * Whether the last refresh still applies to the current chunk.
     */
    private boolean isChunkLoaded() {
        Chunk current = chunk.get();
        return current != null && current.isChunkLoaded;
    }

    private void tryRefresh() {
        if (Utils.CAULDRON_DETECTED || !isChunkLoaded()
                || (tile != null && tile.isInvalid())
                || (tile == null && tracker.markTimeIfDelay(world))) {
            refresh(false);
        }
    }

    public Block getBlock() {
        tryRefresh();

        return block;
    }

    public TileEntity getTile() {
        return getTile(false);
    }

    /**
     * @param forceUpdate Update the tile now instead of waiting for the next regular update. With loadUnloaded, this
     *                    also loads its chunk when needed.
     */
    public TileEntity getTile(boolean forceUpdate) {
        if (!Utils.CAULDRON_DETECTED && tile != null && !tile.isInvalid() && isChunkLoaded()) {
            return tile;
        }

        if (Utils.CAULDRON_DETECTED || !isChunkLoaded()
                || (forceUpdate && tile != null && tile.isInvalid())
                || tracker.markTimeIfDelay(world)) {
            refresh(forceUpdate && loadUnloaded);

            if (tile != null && !tile.isInvalid()) {
                return tile;
            }
        }

        return null;
    }

    public boolean exists() {
        return world.blockExists(x, y, z);
    }

    public static TileBuffer[] makeBuffer(World world, int x, int y, int z, boolean loadUnloaded) {
        TileBuffer[] buffer = new TileBuffer[6];

        for (int i = 0; i < 6; i++) {
            ForgeDirection d = ForgeDirection.getOrientation(i);
            buffer[i] = new TileBuffer(world, x + d.offsetX, y + d.offsetY, z + d.offsetZ, loadUnloaded);
        }

        return buffer;
    }
}
