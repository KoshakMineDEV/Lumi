package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteWall extends BlockCalciteWall {

    public BlockPolishedCalciteWall() {
        this(0);
    }

    public BlockPolishedCalciteWall(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return POLISHED_CALCITE_WALL;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_WALL;
    }

    @Override
    public String getName() {
        return "Polished Calcite Wall";
    }
}
