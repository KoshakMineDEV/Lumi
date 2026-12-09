package cn.nukkit.network.protocol;

import cn.nukkit.network.protocol.types.ExperimentData;
import cn.nukkit.resourcepacks.ResourcePack;
import cn.nukkit.utils.Utils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.ToString;

import java.util.List;

@ToString
public class ResourcePackStackPacket extends DataPacket {

    public static final byte NETWORK_ID = ProtocolInfo.RESOURCE_PACK_STACK_PACKET;

    public boolean mustAccept = false;
    public ResourcePack[] behaviourPackStack = ResourcePack.EMPTY_ARRAY;
    public ResourcePack[] resourcePackStack = ResourcePack.EMPTY_ARRAY;
    /**
     * Below v1.16.100
     */
    public boolean isExperimental = false;
    /**
     * v1.16.100 and above
     */
    public final List<ExperimentData> experiments = new ObjectArrayList<>();
    /**
     * @since v671
     */
    public boolean hasEditorPacks;
    /**
     * v2259+ bit flags: 0x1 Core, 0x2 Annotation; defaults to Core when {@link #hasEditorPacks} is set.
     *
     * @since v2259 1.26.70
     */
    public int editorPackTypes = -1;

    /**
     * 兼容NK插件，MOT不使用这个字段
     */
    @Deprecated
    public String gameVersion = Utils.getVersionByProtocol(ProtocolInfo.CURRENT_PROTOCOL);

    @Override
    public void decode() {
    }

    @Override
    public void encode() {
        this.reset();
        this.putBoolean(this.mustAccept);
        if (protocol < ProtocolInfo.v1_21_130) {
            this.putUnsignedVarInt(this.behaviourPackStack.length);
            for (ResourcePack entry : this.behaviourPackStack) {
                this.putString(entry.getPackId().toString());
                this.putString(entry.getPackVersion());
                if (this.protocol >= 313) {
                    this.putString("");
                }
            }
        }
        this.putUnsignedVarInt(this.resourcePackStack.length);
        for (ResourcePack entry : this.resourcePackStack) {
            this.putString(entry.getPackId().toString());
            this.putString(entry.getPackVersion());
            if (this.protocol >= 313) {
                this.putString("");
            }
        }
        if (this.protocol >= 313) {
            if (protocol >= 388) {
                this.putString(Utils.getVersionByProtocol(protocol));
            }
            this.putLInt(this.experiments.size());
            for (ExperimentData experimentData : this.experiments) {
                this.putString(experimentData.getName());
                this.putBoolean(experimentData.isEnabled());
            }
            this.putBoolean(!this.experiments.isEmpty()); // Were experiments previously toggled
            if (this.protocol >= ProtocolInfo.v1_26_70) {
                int packTypes = this.editorPackTypes >= 0 ? this.editorPackTypes : (this.hasEditorPacks ? 0x1 : 0);
                this.putByte((byte) packTypes);
            } else if (this.protocol >= ProtocolInfo.v1_20_80) {
                this.putBoolean(this.hasEditorPacks);
            }
        }
    }

    @Override
    public byte pid() {
        return NETWORK_ID;
    }
}
