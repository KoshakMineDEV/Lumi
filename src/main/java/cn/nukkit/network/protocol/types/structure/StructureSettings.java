package cn.nukkit.network.protocol.types.structure;

import cn.nukkit.math.BlockVector3;
import cn.nukkit.math.Vector3f;
import cn.nukkit.utils.BinaryStream;

/**
 * Structure editor settings shared by the Bedrock structure packets.
 */
public class StructureSettings {

    public String paletteName = "";
    public boolean ignoringEntities;
    public boolean ignoringBlocks;
    public boolean nonTickingPlayersAndTickingAreasEnabled = true;
    public int sizeX;
    public int sizeY;
    public int sizeZ;
    public int offsetX;
    public int offsetY;
    public int offsetZ;
    public long lastEditedByEntityId;
    public int rotation;
    public int mirror;
    public int animationMode;
    public float animationSeconds;
    public float integrity = 100f;
    public int integritySeed;
    public float pivotX;
    public float pivotY;
    public float pivotZ;

    public void read(BinaryStream stream, int protocol) {
        this.paletteName = stream.getString(256);
        this.ignoringEntities = stream.getBoolean();
        this.ignoringBlocks = stream.getBoolean();
        this.nonTickingPlayersAndTickingAreasEnabled = stream.getBoolean();
        BlockVector3 size = stream.getBlockVector3(protocol);
        this.sizeX = size.x;
        this.sizeY = size.y;
        this.sizeZ = size.z;
        BlockVector3 offset = stream.getBlockVector3(protocol);
        this.offsetX = offset.x;
        this.offsetY = offset.y;
        this.offsetZ = offset.z;
        this.lastEditedByEntityId = stream.getVarLong();
        this.rotation = stream.getByte();
        this.mirror = stream.getByte();
        this.animationMode = stream.getByte();
        this.animationSeconds = stream.getLFloat();
        this.integrity = stream.getLFloat();
        this.integritySeed = stream.getLInt();
        Vector3f pivot = stream.getVector3f();
        this.pivotX = pivot.x;
        this.pivotY = pivot.y;
        this.pivotZ = pivot.z;
    }

    public void write(BinaryStream stream, int protocol) {
        stream.putString(this.paletteName);
        stream.putBoolean(this.ignoringEntities);
        stream.putBoolean(this.ignoringBlocks);
        stream.putBoolean(this.nonTickingPlayersAndTickingAreasEnabled);
        stream.putBlockVector3(protocol, this.sizeX, this.sizeY, this.sizeZ);
        stream.putBlockVector3(protocol, this.offsetX, this.offsetY, this.offsetZ);
        stream.putVarLong(this.lastEditedByEntityId);
        stream.putByte((byte) this.rotation);
        stream.putByte((byte) this.mirror);
        stream.putByte((byte) this.animationMode);
        stream.putLFloat(this.animationSeconds);
        stream.putLFloat(this.integrity);
        stream.putLInt(this.integritySeed);
        stream.putVector3f(this.pivotX, this.pivotY, this.pivotZ);
    }
}
