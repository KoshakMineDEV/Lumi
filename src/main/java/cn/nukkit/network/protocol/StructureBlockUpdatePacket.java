package cn.nukkit.network.protocol;

import cn.nukkit.math.BlockVector3;
import cn.nukkit.network.protocol.types.structure.StructureSettings;
import lombok.ToString;

/**
 * Structure block editor sync. Sent by the server to refresh the client UI; the
 * client sends it back with the edited settings (and {@link #powered} set when the
 * player presses the save/load button).
 */
@ToString(exclude = "settings")
public class StructureBlockUpdatePacket extends DataPacket {

    public static final byte NETWORK_ID = ProtocolInfo.STRUCTURE_BLOCK_UPDATE_PACKET;

    public int x;
    public int y;
    public int z;
    public String name = "";
    /**
     * @since v776 1.21.60
     */
    public String filteredName = "";
    public String dataField = "";
    public boolean includingPlayers;
    public boolean boundingBoxVisible;
    /**
     * 0=data 1=save 2=load 3=corner 4=invalid 5=export
     */
    public int type;
    public StructureSettings settings = new StructureSettings();
    /**
     * 0 saves to disk and 1 saves in memory.
     */
    public int redstoneSaveMode;
    public boolean powered;
    public boolean waterlogged;
    /**
     * @since v2259 1.26.70
     */
    public boolean keepStructureVoid;

    @Override
    public byte pid() {
        return NETWORK_ID;
    }

    @Override
    public void decode() {
        BlockVector3 pos = this.getBlockVector3(this.protocol);
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;

        this.decodeEditorData();
        this.powered = this.getBoolean();
        this.waterlogged = this.getBoolean();
        if (this.protocol >= ProtocolInfo.v1_26_70) {
            this.keepStructureVoid = this.getBoolean();
        }
    }

    private void decodeEditorData() {
        this.name = this.getString(256);
        if (this.protocol >= ProtocolInfo.v1_21_60) {
            this.filteredName = this.getString(256);
        } else {
            this.filteredName = this.name;
        }
        this.dataField = this.getString(256);
        this.includingPlayers = this.getBoolean();
        this.boundingBoxVisible = this.getBoolean();
        this.type = this.getVarInt();
        this.settings.read(this, this.protocol);
        if (this.protocol >= ProtocolInfo.v1_26_40) {
            this.redstoneSaveMode = this.getByte();
        } else {
            this.redstoneSaveMode = this.getVarInt();
        }
    }

    @Override
    public void encode() {
        this.reset();
        this.putBlockVector3(this.protocol, this.x, this.y, this.z);
        this.encodeEditorData();
        this.putBoolean(this.powered);
        this.putBoolean(this.waterlogged);
        if (this.protocol >= ProtocolInfo.v1_26_70) {
            this.putBoolean(this.keepStructureVoid);
        }
    }

    private void encodeEditorData() {
        this.putString(this.name);
        if (this.protocol >= ProtocolInfo.v1_21_60) {
            this.putString(this.filteredName);
        }
        this.putString(this.dataField);
        this.putBoolean(this.includingPlayers);
        this.putBoolean(this.boundingBoxVisible);
        this.putVarInt(this.type);
        this.settings.write(this, this.protocol);
        if (this.protocol >= ProtocolInfo.v1_26_40) {
            this.putByte(this.redstoneSaveMode);
        } else {
            this.putVarInt(this.redstoneSaveMode);
        }
    }
}
