package cn.nukkit.item;

import cn.nukkit.network.protocol.ProtocolInfo;

public class ItemRecordFlurry extends ItemRecord implements StringItem {
    public ItemRecordFlurry() {
        super(STRING_IDENTIFIED_ITEM, 0, 1);
    }

    @Override
    public String getSoundId() {
        return "record.flurry";
    }

    @Override
    public String getNamespaceId() {
        return MUSIC_DISC_FLURRY;
    }

    @Override
    public String getNamespaceId(int protocolId) {
        return MUSIC_DISC_FLURRY;
    }

    @Override
    public boolean isSupportedOn(int protocolId) {
        return protocolId >= ProtocolInfo.v1_26_70;
    }
}