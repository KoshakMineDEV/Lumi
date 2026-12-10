package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockSnowBrickSlab extends BlockSlab {

    public BlockSnowBrickSlab() {
        this(0);
    }

    public BlockSnowBrickSlab(int meta) {
        super(meta, SNOW_BRICK_DOUBLE_SLAB);
    }

    @Override
    public int getId() {
        return SNOW_BRICK_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.SNOW_BRICK_SLAB;
    }

    @Override
    public String getName() {
        return "Snow Brick Slab";
    }

    @Override
    public double getHardness() {
        return 0.5;
    }

    @Override
    public double getResistance() {
        return 0.5;
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_SHOVEL;
    }

    @Override
    public int getToolTier() {
        return ItemTool.TIER_WOODEN;
    }

    @Override
    public boolean canHarvestWithHand() {
        return false;
    }

    @Override
    public BlockColor getColor() {
        return BlockColor.SNOW_BLOCK_COLOR;
    }
}
