package cn.nukkit.block;

import cn.nukkit.item.ItemNamespaceId;

public class BlockChiseledPackedIce extends BlockPackedIceBricks {

    @Override
    public int getId() {
        return CHISELED_PACKED_ICE;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.CHISELED_PACKED_ICE;
    }

    @Override
    public String getName() {
        return "Chiseled Packed Ice";
    }
}
