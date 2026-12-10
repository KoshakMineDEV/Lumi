package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteBrickStairs extends BlockCalciteStairs {

    public BlockPolishedCalciteBrickStairs() {
        this(0);
    }

    public BlockPolishedCalciteBrickStairs(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_BRICK_STAIRS;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_BRICK_STAIRS;
    }

    @Override
    public String getName() {
        return "Polished Calcite Brick Stairs";
    }
}
