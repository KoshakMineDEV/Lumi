package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;

public class BlockCalciteWall extends BlockWall {

    public BlockCalciteWall() {
        this(0);
    }

    public BlockCalciteWall(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return CALCITE_WALL;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.CALCITE_WALL;
    }

    @Override
    public String getName() {
        return "Calcite Wall";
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
    public BlockColor getColor() {
        return BlockColor.QUARTZ_BLOCK_COLOR;
    }
}
