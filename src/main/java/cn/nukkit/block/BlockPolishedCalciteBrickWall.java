package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteBrickWall extends BlockCalciteWall {

    public BlockPolishedCalciteBrickWall() {
        this(0);
    }

    public BlockPolishedCalciteBrickWall(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_BRICK_WALL;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_BRICK_WALL;
    }

    @Override
    public String getName() {
        return "Polished Calcite Brick Wall";
    }
}
