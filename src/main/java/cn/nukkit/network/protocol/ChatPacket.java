package cn.nukkit.network.protocol;

import cn.nukkit.network.protocol.types.ChatFormatting;
import cn.nukkit.network.protocol.types.SignedChat;
import cn.nukkit.utils.BinaryStream;
import lombok.ToString;

/**
 * Managed-chat message, used in both directions: clients submit signed chat and servers relay it unmodified.
 *
 * @since v2235 1.26.70.20
 */
@ToString
public class ChatPacket extends DataPacket {

    public static final int NETWORK_ID = ProtocolInfo.CHAT_PACKET;

    /**
     * Signed message block; empty strings mean an unsigned message that receivers may show or drop.
     */
    public SignedChat signedChat = new SignedChat();
    /**
     * Chat room id; absent means the default chat.
     */
    public String roomId;
    /**
     * Free-form server decoration.
     */
    public ChatFormatting formatting;

    @Override
    @Deprecated
    public byte pid() {
        throw new UnsupportedOperationException("Not supported.");
    }

    @Override
    public int packetId() {
        return NETWORK_ID;
    }

    @Override
    public void decode() {
        if (protocol < ProtocolInfo.v1_26_70) {
            throw new UnsupportedOperationException("ChatPacket requires protocol 2259 or newer");
        }
        this.signedChat = SignedChat.get(this);
        this.roomId = this.getOptional(null, s -> s.getString(128));
        this.formatting = this.getOptional(null, ChatFormatting::get);
    }

    @Override
    public void encode() {
        this.reset();
        SignedChat.put(this, this.signedChat);
        this.putOptionalNull(this.roomId, BinaryStream::putString);
        this.putOptionalNull(this.formatting, ChatFormatting::put);
    }
}
