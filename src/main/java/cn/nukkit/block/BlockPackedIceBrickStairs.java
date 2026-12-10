package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockPackedIceBrickStairs extends BlockStairs {

    public BlockPackedIceBrickStairs() {
        this(0);
    }

    public BlockPackedIceBrickStairs(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return PACKED_ICE_BRICK_STAIRS;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.PACKED_ICE_BRICK_STAIRS;
    }

    @Override
    public String getName() {
        return "Packed Ice Brick Stairs";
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
        return ItemTool.TYPE_PICKAXE;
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
        return BlockColor.ICE_BLOCK_COLOR;
    }
}
