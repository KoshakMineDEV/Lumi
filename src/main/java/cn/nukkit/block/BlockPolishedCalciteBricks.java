package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockPolishedCalciteBricks extends BlockPolishedCalcite {

    @Override
    public int getId() {
        return POLISHED_CALCITE_BRICKS;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.POLISHED_CALCITE_BRICKS;
    }

    @Override
    public String getName() {
        return "Polished Calcite Bricks";
    }
}
