package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalcite extends BlockCalcite {

    @Override
    public int getId() {
        return POLISHED_CALCITE;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE;
    }

    @Override
    public String getName() {
        return "Polished Calcite";
    }

    @Override
    public BlockColor getColor() {
        return BlockColor.QUARTZ_BLOCK_COLOR;
    }
}
