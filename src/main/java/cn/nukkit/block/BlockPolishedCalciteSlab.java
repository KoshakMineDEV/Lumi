package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteSlab extends BlockCalciteSlab {

    public BlockPolishedCalciteSlab() {
        this(0);
    }

    public BlockPolishedCalciteSlab(int meta) {
        super(meta, POLISHED_CALCITE_DOUBLE_SLAB);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_SLAB;
    }

    @Override
    public String getName() {
        return "Polished Calcite Slab";
    }
}
