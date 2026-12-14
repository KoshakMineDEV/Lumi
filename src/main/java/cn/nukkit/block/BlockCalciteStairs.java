package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockCalciteStairs extends BlockStairs {

    public BlockCalciteStairs() {
        this(0);
    }

    public BlockCalciteStairs(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return CALCITE_STAIRS;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.CALCITE_STAIRS;
    }

    @Override
    public String getName() {
        return "Calcite Stairs";
    }

    @Override
    public double getHardness() {
        return 0.75;
    }

    @Override
    public double getResistance() {
        return 0.75;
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
        return BlockColor.QUARTZ_BLOCK_COLOR;
    }
}
