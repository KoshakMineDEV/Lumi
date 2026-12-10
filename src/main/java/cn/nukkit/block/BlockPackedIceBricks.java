package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockPackedIceBricks extends BlockSolid {

    @Override
    public int getId() {
        return PACKED_ICE_BRICKS;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.PACKED_ICE_BRICKS;
    }

    @Override
    public String getName() {
        return "Packed Ice Bricks";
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
