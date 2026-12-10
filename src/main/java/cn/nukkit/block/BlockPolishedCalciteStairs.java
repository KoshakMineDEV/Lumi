package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteStairs extends BlockCalciteStairs {

    public BlockPolishedCalciteStairs() {
        this(0);
    }

    public BlockPolishedCalciteStairs(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_STAIRS;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_STAIRS;
    }

    @Override
    public String getName() {
        return "Polished Calcite Stairs";
    }
}
