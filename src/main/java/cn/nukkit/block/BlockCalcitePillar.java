package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;

public class BlockCalcitePillar extends BlockBasalt {

    public BlockCalcitePillar() {
        this(0);
    }

    public BlockCalcitePillar(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return CALCITE_PILLAR;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.CALCITE_PILLAR;
    }

    @Override
    public String getName() {
        return "Calcite Pillar";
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
