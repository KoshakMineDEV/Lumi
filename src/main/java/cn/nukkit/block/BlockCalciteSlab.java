package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockCalciteSlab extends BlockSlab {

    public BlockCalciteSlab() {
        this(0);
    }

    public BlockCalciteSlab(int meta) {
        this(meta, CALCITE_DOUBLE_SLAB);
    }

    protected BlockCalciteSlab(int meta, int doubleSlabId) {
        super(meta, doubleSlabId);
    }

    @Override
    public int getId() {
        return CALCITE_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.CALCITE_SLAB;
    }

    @Override
    public String getName() {
        return "Calcite Slab";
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
