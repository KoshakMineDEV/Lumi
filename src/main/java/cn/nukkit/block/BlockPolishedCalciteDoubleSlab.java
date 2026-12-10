package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteDoubleSlab extends BlockCalciteDoubleSlab {

    public BlockPolishedCalciteDoubleSlab() {
        this(0);
    }

    public BlockPolishedCalciteDoubleSlab(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_DOUBLE_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_DOUBLE_SLAB;
    }

    @Override
    public String getName() {
        return "Double Polished Calcite Slab";
    }

    @Override
    protected int getSingleSlabId() {
        return POLISHED_CALCITE_SLAB;
    }
}
