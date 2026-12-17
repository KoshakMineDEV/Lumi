package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteBrickDoubleSlab extends BlockCalciteDoubleSlab {

    public BlockPolishedCalciteBrickDoubleSlab() {
        this(0);
    }

    public BlockPolishedCalciteBrickDoubleSlab(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_BRICK_DOUBLE_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_BRICK_DOUBLE_SLAB;
    }

    @Override
    public String getName() {
        return "Double Polished Calcite Brick Slab";
    }

    @Override
    protected int getSingleSlabId() {
        return POLISHED_CALCITE_BRICK_SLAB;
    }
}
