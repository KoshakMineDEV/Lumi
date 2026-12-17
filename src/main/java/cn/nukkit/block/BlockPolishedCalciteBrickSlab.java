package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteBrickSlab extends BlockCalciteSlab {

    public BlockPolishedCalciteBrickSlab() {
        this(0);
    }

    public BlockPolishedCalciteBrickSlab(int meta) {
        super(meta, POLISHED_CALCITE_BRICK_DOUBLE_SLAB);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_BRICK_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_BRICK_SLAB;
    }

    @Override
    public String getName() {
        return "Polished Calcite Brick Slab";
    }
}
