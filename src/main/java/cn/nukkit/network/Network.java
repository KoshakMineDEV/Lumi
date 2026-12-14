package cn.nukkit.network;

import cn.nukkit.Nukkit;
import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.server.DataPacketDecodeEvent;
import cn.nukkit.network.process.DataPacketManager;
import cn.nukkit.network.protocol.*;
import cn.nukkit.network.protocol.exception.DataPacketDecodeException;
import cn.nukkit.utils.BinaryStream;
import cn.nukkit.utils.Utils;
import cn.nukkit.utils.VarInt;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.log4j.Log4j2;
import org.jetbrains.annotations.NotNull;
import oshi.SystemInfo;
import oshi.hardware.NetworkIF;

import javax.annotation.Nonnegative;
import java.io.ByteArrayInputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ProtocolException;
import java.util.*;
import java.util.function.Supplier;

/**
 * @author MagicDroidX
 * Nukkit Project
 */
@Log4j2
public class Network {

    private PacketPool packetPool;
    private PacketPool packetPoolCurrent;

    private final Server server;

    private final Set<SourceInterface> interfaces = new HashSet<>();

    private final Set<AdvancedSourceInterface> advancedInterfaces = new HashSet<>();

    /*private double upload = 0;
    private double download = 0;*/

    private String name;
    private String subName;

    private final List<NetworkIF> hardWareNetworkInterfaces;
    private final LinkedList<NetWorkStatisticData> netWorkStatisticDataList = new LinkedList<>();

    public Network(Server server) {
        this.registerPackets();
        DataPacketManager.registerDefaultProcessors();
        this.server = server;
        List<NetworkIF> tmpIfs = null;
        try {
            tmpIfs = new SystemInfo().getHardware().getNetworkIFs();
        } catch (Throwable t) {
            log.warn(Server.getInstance().getLanguage().get("nukkit.start.hardwareMonitorDisabled"));
        } finally {
            this.hardWareNetworkInterfaces = tmpIfs;
        }
    }

    @Deprecated
    public void addStatistics(double upload, double download) {
        /*this.upload += upload;
        this.download += download;*/
    }

    public double getUpload() {
        //return upload;
        if (netWorkStatisticDataList.size() < 2) {
            return 0;
        }
        return netWorkStatisticDataList.get(1).upload - netWorkStatisticDataList.get(0).upload;
    }

    public double getDownload() {
        //return download;
        if (netWorkStatisticDataList.size() < 2) {
            return 0;
        }
        return netWorkStatisticDataList.get(1).download - netWorkStatisticDataList.get(0).download;
    }

    public void resetStatistics() {
        /*this.upload = 0;
        this.download = 0;*/
        long upload = 0;
        long download = 0;
        if (netWorkStatisticDataList.size() > 1) {
            netWorkStatisticDataList.removeFirst();
        }
        if (this.hardWareNetworkInterfaces != null) {
            for (NetworkIF networkIF : this.hardWareNetworkInterfaces) {
                networkIF.updateAttributes();
                upload += networkIF.getBytesSent();
                download += networkIF.getBytesRecv();
            }
        }
        netWorkStatisticDataList.add(new NetWorkStatisticData(upload, download));
    }

    public Set<SourceInterface> getInterfaces() {
        return interfaces;
    }

    public void processInterfaces() {
        for (SourceInterface interfaz : this.interfaces) {
            try {
                interfaz.process();
            } catch (Exception e) {
                if (Nukkit.DEBUG > 1) {
                    this.server.getLogger().logException(e);
                }

                interfaz.emergencyShutdown();
                this.unregisterInterface(interfaz);
                log.fatal(this.server.getLanguage().translateString("nukkit.server.networkError", new String[]{interfaz.getClass().getName(), Utils.getExceptionMessage(e)}));
            }
        }
    }

    public void registerInterface(SourceInterface interfaz) {
        this.interfaces.add(interfaz);
        if (interfaz instanceof AdvancedSourceInterface) {
            this.advancedInterfaces.add((AdvancedSourceInterface) interfaz);
            ((AdvancedSourceInterface) interfaz).setNetwork(this);
        }
        interfaz.setName(this.name + "!@#" + this.subName);
    }

    public void unregisterInterface(SourceInterface sourceInterface) {
        this.interfaces.remove(sourceInterface);
        if (sourceInterface instanceof AdvancedSourceInterface) {
            this.advancedInterfaces.remove(sourceInterface);
        }
    }

    public void setName(String name) {
        this.name = name;
        this.updateName();
    }

    public String getName() {
        return name;
    }

    public String getSubName() {
        return subName;
    }

    public void setSubName(String subName) {
        this.subName = subName;
    }

    public void updateName() {
        for (SourceInterface interfaz : this.interfaces) {
            interfaz.setName(this.name + "!@#" + this.subName);
        }
    }

    @Deprecated
    public void registerPacket(byte id, Class<? extends DataPacket> clazz, Supplier<DataPacket> supplier) {
        this.registerPacket(ProtocolInfo.CURRENT_PROTOCOL, id, clazz, supplier);
    }

    public void registerPacket(@Nonnegative int protocol, byte id, Class<? extends DataPacket> clazz, Supplier<DataPacket> supplier) {
        PacketPool pool = this.getPacketPool(protocol);
        if (pool != null) {
            this.setPacketPool(protocol, pool.toBuilder()
                    .registerPacket(id, clazz, supplier)
                    .build()
            );
        }
    }

    @Deprecated
    public void registerPacketNew(@Nonnegative int id, @NotNull Class<? extends DataPacket> clazz, Supplier<DataPacket> supplier) {
        this.registerPacketNew(ProtocolInfo.CURRENT_PROTOCOL, id, clazz, supplier);
    }

    public void registerPacketNew(@Nonnegative int protocol, @Nonnegative int id, @NotNull Class<? extends DataPacket> clazz, Supplier<DataPacket> supplier) {
        PacketPool pool = this.getPacketPool(protocol);
        if (pool != null) {
            this.setPacketPool(protocol, pool.toBuilder()
                    .registerPacket(id, clazz, supplier)
                    .build()
            );
        }
    }

    public Server getServer() {
        return server;
    }

    public List<NetworkIF> getHardWareNetworkInterfaces() {
        return hardWareNetworkInterfaces;
    }

    /** Decode a batch atomically and report work for NetherNet's bounded ingress queue. */
    public BatchProcessResult processBatchMeasured(byte[] payload, Collection<DataPacket> packets, CompressionProvider compression,
                                                   int raknetProtocol, Player player, boolean warnOnFailure) {
        int maxSize = player != null && player.getSkin() == null ? 6291456 : 3145728;
        byte[] data;
        try {
            data = compression.decompress(payload, maxSize);
        } catch (Exception e) {
            if (warnOnFailure) log.warn("Unable to decompress NetherNet batch", e);
            return new BatchProcessResult(false, maxSize, 1300, e);
        }
        if (data.length > maxSize) {
            return new BatchProcessResult(false, data.length, 0, new ProtocolException("Decompressed batch exceeds " + maxSize + " bytes"));
        }
        BinaryStream stream = new BinaryStream(data);
        List<DataPacket> decoded = new ArrayList<>();
        int count = 0;
        try {
            while (!stream.feof()) {
                if (++count > 1300) throw new ProtocolException("Too many packets in batch");
                long length = stream.getUnsignedVarInt();
                if (length <= 0 || length > stream.getCount() - stream.getOffset()) {
                    throw new ProtocolException("Invalid batch frame length: " + length);
                }
                byte[] buf = stream.get((int) length);
                ByteArrayInputStream input = new ByteArrayInputStream(buf);
                int packetId;
                switch (raknetProtocol) {
                    case 7 -> packetId = input.read();
                    case 8 -> {
                        packetId = input.read();
                        if (input.skip(2L) != 2L) throw new ProtocolException("Truncated legacy packet header");
                    }
                    default -> packetId = (int) VarInt.readUnsignedVarInt(input) & 0x3ff;
                }
                int protocol = player == null ? ProtocolInfo.CURRENT_PROTOCOL : player.protocol;
                DataPacket packet = this.getPacket(packetId, protocol);
                if (packet == null) continue;
                packet.protocol = player == null ? Integer.MAX_VALUE : player.protocol;
                packet.setBuffer(buf, buf.length - input.available());
                if (!new DataPacketDecodeEvent(player, packet).call()) {
                    // Plugin cancellation is intentional, not a malformed batch.
                    packets.addAll(decoded);
                    return new BatchProcessResult(true, data.length, count, null);
                }
                packet.decode();
                decoded.add(packet);
            }
            if (count == 0) throw new ProtocolException("Empty batch");
            packets.addAll(decoded);
            return new BatchProcessResult(true, data.length, count, null);
        } catch (Exception e) {
            if (warnOnFailure) log.warn("Unable to decode NetherNet batch", e);
            return new BatchProcessResult(false, data.length, Math.min(count, 1300), e);
        }
    }

    public record BatchProcessResult(boolean success, int decompressedBytes, int framedPackets, Throwable failure) {
    }

    public void processBatch(byte[] payload, Collection<DataPacket> packets, CompressionProvider compression, int raknetProtocol, Player player) {
        int maxSize = 3145728; // 3 * 1024 * 1024
        if (player != null && player.getSkin() == null) {
            maxSize = 6291456; // 6 * 1024 * 1024
        }
        byte[] data;
        try {
            data = compression.decompress(payload, maxSize);
        } catch (Exception e) {
            log.debug("Exception while inflating batch packet", e);
            return;
        }

        BinaryStream stream = new BinaryStream(data);
        try {
            int count = 0;
            while (!stream.feof()) {
                count++;
                if (count >= 1000) {
                    throw new ProtocolException("Illegal batch with " + count + " packets");
                }
                byte[] buf = stream.getByteArray();

                ByteArrayInputStream bais = new ByteArrayInputStream(buf);

                int packetId;
                switch (raknetProtocol) {
                    case 7:
                        packetId = bais.read();
                        break;
                    case 8:
                        packetId = bais.read();
                        bais.skip(2L);
                        break;
                    default:
                        int header = (int) VarInt.readUnsignedVarInt(bais);
                        // | Client ID | Sender ID | Packet ID |
                        // |   2 bits  |   2 bits  |  10 bits  |
                        packetId = header & 0x3FF;
                        break;
                }

                DataPacket pk = this.getPacket(packetId, player == null ? ProtocolInfo.CURRENT_PROTOCOL : player.protocol);

                if (pk != null) {
                    pk.protocol = player == null ? Integer.MAX_VALUE : player.protocol;
                    pk.setBuffer(buf, buf.length - bais.available());

                    try {
                        if (raknetProtocol > 8) {
                            DataPacketDecodeEvent event = new DataPacketDecodeEvent(player, pk);

                            if (!event.call()) {
                                return;
                            }

                            pk.decode();
                        } else { // version < 1.6
                            pk.setBuffer(buf, 3);

                            DataPacketDecodeEvent event = new DataPacketDecodeEvent(player, pk);

                            if (!event.call()) {
                                return;
                            }

                            pk.decode();
                        }
                    } catch (DataPacketDecodeException e) {
                        if(player != null) {
                            player.close("", "Unable to decode " + pk.getClass().getSimpleName());
                        }
                        return;
                    } catch (Exception e) {
                        if (log.isTraceEnabled()) {
                            log.trace("Dumping Packet\n{}", ByteBufUtil.prettyHexDump(Unpooled.wrappedBuffer(buf)));
                        }

                        log.error("Unable to decode packet", e);
                        throw new IllegalStateException("Unable to decode " + pk.getClass().getSimpleName());
                    }

                    packets.add(pk);
                } else {
                    log.debug("Received unknown packet with ID: {}", Integer.toHexString(packetId));
                }
            }
        } catch (Exception e) {
            if (log.isDebugEnabled()) {
                log.debug("Error whilst decoding batch packet", e);
            }
        }
    }

    /**
     * Process packets obtained from batch packets
     * Required to perform additional analyses and filter unnecessary packets
     *
     * @param packets packets
     */
    @Deprecated
    public void processPackets(Player player, List<DataPacket> packets) {
        if (packets.isEmpty()) return;
        packets.forEach(player::handleDataPacket);
    }

    @Deprecated
    public DataPacket getPacket(byte id) {
        return getPacket(id & 0xff);
    }

    @Deprecated
    public DataPacket getPacket(int id) {
        Server.mvw("Network#getPacket(int id)");
        return getPacket(id, ProtocolInfo.CURRENT_PROTOCOL);
    }

    public DataPacket getPacket(int id, int protocol) {
        return getPacketPool(protocol).getPacket(id);
    }

    public PacketPool getPacketPool(int protocol) {
        if (protocol >= ProtocolInfo.v1_21_80) {
            return this.packetPoolCurrent;
        }
        return this.packetPool;
    }

    public void setPacketPool(int protocol, PacketPool packetPool) {
        if (protocol >= ProtocolInfo.v1_21_80) {
            this.packetPoolCurrent = packetPool;
        } else {
            this.packetPool = packetPool;
        }
    }

    public void sendPacket(InetSocketAddress socketAddress, ByteBuf payload) {
        for (AdvancedSourceInterface sourceInterface : this.advancedInterfaces) {
            sourceInterface.sendRawPacket(socketAddress, payload);
        }
    }

    public void blockAddress(InetAddress address) {
        for (AdvancedSourceInterface sourceInterface : this.advancedInterfaces) {
            sourceInterface.blockAddress(address);
        }
    }

    public void blockAddress(InetAddress address, int timeout) {
        for (AdvancedSourceInterface sourceInterface : this.advancedInterfaces) {
            sourceInterface.blockAddress(address, timeout);
        }
    }

    public void unblockAddress(InetAddress address) {
        for (AdvancedSourceInterface sourceInterface : this.advancedInterfaces) {
            sourceInterface.unblockAddress(address);
        }
    }

    private void registerPackets() {
        this.packetPool = PacketPool.builder()
                .protocolVersion(ProtocolInfo.v1_20_0_23)
                .minecraftVersion(Utils.getVersionByProtocol(ProtocolInfo.v1_20_0_23))
                .registerPacket(ProtocolInfo.SERVER_TO_CLIENT_HANDSHAKE_PACKET, ServerToClientHandshakePacket.class, ServerToClientHandshakePacket::new)
                .registerPacket(ProtocolInfo.CLIENT_TO_SERVER_HANDSHAKE_PACKET, ClientToServerHandshakePacket.class, ClientToServerHandshakePacket::new)
                .registerPacket(ProtocolInfo.ADD_ENTITY_PACKET, AddEntityPacket.class, AddEntityPacket::new)
                .registerPacket(ProtocolInfo.ADD_ITEM_ENTITY_PACKET, AddItemEntityPacket.class, AddItemEntityPacket::new)
                .registerPacket(ProtocolInfo.ADD_PAINTING_PACKET, AddPaintingPacket.class, AddPaintingPacket::new)
                .registerPacket(ProtocolInfo.TICK_SYNC_PACKET, TickSyncPacket.class, TickSyncPacket::new)
                .registerPacket(ProtocolInfo.ADD_PLAYER_PACKET, AddPlayerPacket.class, AddPlayerPacket::new)
                .registerPacket(ProtocolInfo.ANIMATE_PACKET, AnimatePacket.class, AnimatePacket::new)
                .registerPacket(ProtocolInfo.SETTINGS_COMMAND_PACKET, SettingsCommandPacket.class, SettingsCommandPacket::new)
                .registerPacket(ProtocolInfo.ANVIL_DAMAGE_PACKET, AnvilDamagePacket.class, AnvilDamagePacket::new)
                .registerPacket(ProtocolInfo.AVAILABLE_COMMANDS_PACKET, AvailableCommandsPacket.class, AvailableCommandsPacket::new)
                .registerPacket(ProtocolInfo.BATCH_PACKET, BatchPacket.class, BatchPacket::new)
                .registerPacket(ProtocolInfo.BLOCK_ENTITY_DATA_PACKET, BlockEntityDataPacket.class, BlockEntityDataPacket::new)
                .registerPacket(ProtocolInfo.BLOCK_EVENT_PACKET, BlockEventPacket.class, BlockEventPacket::new)
                .registerPacket(ProtocolInfo.BLOCK_PICK_REQUEST_PACKET, BlockPickRequestPacket.class, BlockPickRequestPacket::new)
                .registerPacket(ProtocolInfo.BOOK_EDIT_PACKET, BookEditPacket.class, BookEditPacket::new)
                .registerPacket(ProtocolInfo.NPC_REQUEST_PACKET, NPCRequestPacket.class, NPCRequestPacket::new)
                .registerPacket(ProtocolInfo.BOSS_EVENT_PACKET, BossEventPacket.class, BossEventPacket::new)
                .registerPacket(ProtocolInfo.CHANGE_DIMENSION_PACKET, ChangeDimensionPacket.class, ChangeDimensionPacket::new)
                .registerPacket(ProtocolInfo.CHUNK_RADIUS_UPDATED_PACKET, ChunkRadiusUpdatedPacket.class, ChunkRadiusUpdatedPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_MAP_ITEM_DATA_PACKET, ClientboundMapItemDataPacket.class, ClientboundMapItemDataPacket::new)
                .registerPacket(ProtocolInfo.COMMAND_REQUEST_PACKET, CommandRequestPacket.class, CommandRequestPacket::new)
                .registerPacket(ProtocolInfo.CONTAINER_CLOSE_PACKET, ContainerClosePacket.class, ContainerClosePacket::new)
                .registerPacket(ProtocolInfo.CONTAINER_OPEN_PACKET, ContainerOpenPacket.class, ContainerOpenPacket::new)
                .registerPacket(ProtocolInfo.CONTAINER_SET_DATA_PACKET, ContainerSetDataPacket.class, ContainerSetDataPacket::new)
                .registerPacket(ProtocolInfo.CRAFTING_DATA_PACKET, CraftingDataPacket.class, CraftingDataPacket::new)
                .registerPacket(ProtocolInfo.CRAFTING_EVENT_PACKET, CraftingEventPacket.class, CraftingEventPacket::new)
                .registerPacket(ProtocolInfo.DISCONNECT_PACKET, DisconnectPacket.class, DisconnectPacket::new)
                .registerPacket(ProtocolInfo.ENTITY_EVENT_PACKET, EntityEventPacket.class, EntityEventPacket::new)
                .registerPacket(ProtocolInfo.ENTITY_FALL_PACKET, EntityFallPacket.class, EntityFallPacket::new)
                .registerPacket(ProtocolInfo.FULL_CHUNK_DATA_PACKET, LevelChunkPacket.class, LevelChunkPacket::new)
                .registerPacket(ProtocolInfo.GAME_RULES_CHANGED_PACKET, GameRulesChangedPacket.class, GameRulesChangedPacket::new)
                .registerPacket(ProtocolInfo.HURT_ARMOR_PACKET, HurtArmorPacket.class, HurtArmorPacket::new)
                .registerPacket(ProtocolInfo.INTERACT_PACKET, InteractPacket.class, InteractPacket::new)
                .registerPacket(ProtocolInfo.INVENTORY_CONTENT_PACKET, InventoryContentPacket.class, InventoryContentPacket::new)
                .registerPacket(ProtocolInfo.INVENTORY_SLOT_PACKET, InventorySlotPacket.class, InventorySlotPacket::new)
                .registerPacket(ProtocolInfo.ITEM_STACK_REQUEST_PACKET, ItemStackRequestPacket.class, ItemStackRequestPacket::new)
                .registerPacket(ProtocolInfo.ITEM_STACK_RESPONSE_PACKET, ItemStackResponsePacket.class, ItemStackResponsePacket::new)
                .registerPacket(ProtocolInfo.INVENTORY_TRANSACTION_PACKET, InventoryTransactionPacket.class, InventoryTransactionPacket::new)
                .registerPacket(ProtocolInfo.ITEM_FRAME_DROP_ITEM_PACKET, ItemFrameDropItemPacket.class, ItemFrameDropItemPacket::new)
                .registerPacket(ProtocolInfo.LEVEL_EVENT_PACKET, LevelEventPacket.class, LevelEventPacket::new)
                .registerPacket(ProtocolInfo.LEVEL_SOUND_EVENT_PACKET_V1, LevelSoundEventPacketV1.class, LevelSoundEventPacketV1::new)
                .registerPacket(ProtocolInfo.LOGIN_PACKET, LoginPacket.class, LoginPacket::new)
                .registerPacket(ProtocolInfo.MAP_INFO_REQUEST_PACKET, MapInfoRequestPacket.class, MapInfoRequestPacket::new)
                .registerPacket(ProtocolInfo.MOB_ARMOR_EQUIPMENT_PACKET, MobArmorEquipmentPacket.class, MobArmorEquipmentPacket::new)
                .registerPacket(ProtocolInfo.MOB_EQUIPMENT_PACKET, MobEquipmentPacket.class, MobEquipmentPacket::new)
                .registerPacket(ProtocolInfo.MODAL_FORM_REQUEST_PACKET, ModalFormRequestPacket.class, ModalFormRequestPacket::new)
                .registerPacket(ProtocolInfo.MODAL_FORM_RESPONSE_PACKET, ModalFormResponsePacket.class, ModalFormResponsePacket::new)
                .registerPacket(ProtocolInfo.MOVE_ENTITY_ABSOLUTE_PACKET, MoveEntityAbsolutePacket.class, MoveEntityAbsolutePacket::new)
                .registerPacket(ProtocolInfo.MOVE_PLAYER_PACKET, MovePlayerPacket.class, MovePlayerPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_ACTION_PACKET, PlayerActionPacket.class, PlayerActionPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_INPUT_PACKET, PlayerInputPacket.class, PlayerInputPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_LIST_PACKET, PlayerListPacket.class, PlayerListPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_HOTBAR_PACKET, PlayerHotbarPacket.class, PlayerHotbarPacket::new)
                .registerPacket(ProtocolInfo.PLAY_SOUND_PACKET, PlaySoundPacket.class, PlaySoundPacket::new)
                .registerPacket(ProtocolInfo.PLAY_STATUS_PACKET, PlayStatusPacket.class, PlayStatusPacket::new)
                .registerPacket(ProtocolInfo.REMOVE_ENTITY_PACKET, RemoveEntityPacket.class, RemoveEntityPacket::new)
                .registerPacket(ProtocolInfo.REQUEST_CHUNK_RADIUS_PACKET, RequestChunkRadiusPacket.class, RequestChunkRadiusPacket::new)
                .registerPacket(ProtocolInfo.RESOURCE_PACKS_INFO_PACKET, ResourcePacksInfoPacket.class, ResourcePacksInfoPacket::new)
                .registerPacket(ProtocolInfo.RESOURCE_PACK_STACK_PACKET, ResourcePackStackPacket.class, ResourcePackStackPacket::new)
                .registerPacket(ProtocolInfo.RESOURCE_PACK_CLIENT_RESPONSE_PACKET, ResourcePackClientResponsePacket.class, ResourcePackClientResponsePacket::new)
                .registerPacket(ProtocolInfo.RESOURCE_PACK_DATA_INFO_PACKET, ResourcePackDataInfoPacket.class, ResourcePackDataInfoPacket::new)
                .registerPacket(ProtocolInfo.RESOURCE_PACK_CHUNK_DATA_PACKET, ResourcePackChunkDataPacket.class, ResourcePackChunkDataPacket::new)
                .registerPacket(ProtocolInfo.RESOURCE_PACK_CHUNK_REQUEST_PACKET, ResourcePackChunkRequestPacket.class, ResourcePackChunkRequestPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_SKIN_PACKET, PlayerSkinPacket.class, PlayerSkinPacket::new)
                .registerPacket(ProtocolInfo.RESPAWN_PACKET, RespawnPacket.class, RespawnPacket::new)
                .registerPacket(ProtocolInfo.RIDER_JUMP_PACKET, RiderJumpPacket.class, RiderJumpPacket::new)
                .registerPacket(ProtocolInfo.SET_COMMANDS_ENABLED_PACKET, SetCommandsEnabledPacket.class, SetCommandsEnabledPacket::new)
                .registerPacket(ProtocolInfo.SET_DIFFICULTY_PACKET, SetDifficultyPacket.class, SetDifficultyPacket::new)
                .registerPacket(ProtocolInfo.SET_ENTITY_DATA_PACKET, SetEntityDataPacket.class, SetEntityDataPacket::new)
                .registerPacket(ProtocolInfo.SET_ENTITY_LINK_PACKET, SetEntityLinkPacket.class, SetEntityLinkPacket::new)
                .registerPacket(ProtocolInfo.SET_ENTITY_MOTION_PACKET, SetEntityMotionPacket.class, SetEntityMotionPacket::new)
                .registerPacket(ProtocolInfo.SET_HEALTH_PACKET, SetHealthPacket.class, SetHealthPacket::new)
                .registerPacket(ProtocolInfo.SET_PLAYER_GAME_TYPE_PACKET, SetPlayerGameTypePacket.class, SetPlayerGameTypePacket::new)
                .registerPacket(ProtocolInfo.SET_SPAWN_POSITION_PACKET, SetSpawnPositionPacket.class, SetSpawnPositionPacket::new)
                .registerPacket(ProtocolInfo.SET_TITLE_PACKET, SetTitlePacket.class, SetTitlePacket::new)
                .registerPacket(ProtocolInfo.SET_TIME_PACKET, SetTimePacket.class, SetTimePacket::new)
                .registerPacket(ProtocolInfo.SERVER_SETTINGS_REQUEST_PACKET, ServerSettingsRequestPacket.class, ServerSettingsRequestPacket::new)
                .registerPacket(ProtocolInfo.SERVER_SETTINGS_RESPONSE_PACKET, ServerSettingsResponsePacket.class, ServerSettingsResponsePacket::new)
                .registerPacket(ProtocolInfo.SHOW_CREDITS_PACKET, ShowCreditsPacket.class, ShowCreditsPacket::new)
                .registerPacket(ProtocolInfo.SPAWN_EXPERIENCE_ORB_PACKET, SpawnExperienceOrbPacket.class, SpawnExperienceOrbPacket::new)
                .registerPacket(ProtocolInfo.START_GAME_PACKET, StartGamePacket.class, StartGamePacket::new)
                .registerPacket(ProtocolInfo.TAKE_ITEM_ENTITY_PACKET, TakeItemEntityPacket.class, TakeItemEntityPacket::new)
                .registerPacket(ProtocolInfo.TEXT_PACKET, TextPacket.class, TextPacket::new)
                .registerPacket(ProtocolInfo.SERVER_POST_MOVE_POSITION, ServerPostMovePositionPacket.class, ServerPostMovePositionPacket::new)
                .registerPacket(ProtocolInfo.TRANSFER_PACKET, TransferPacket.class, TransferPacket::new)
                .registerPacket(ProtocolInfo.UPDATE_ATTRIBUTES_PACKET, UpdateAttributesPacket.class, UpdateAttributesPacket::new)
                .registerPacket(ProtocolInfo.UPDATE_BLOCK_PACKET, UpdateBlockPacket.class, UpdateBlockPacket::new)
                .registerPacket(ProtocolInfo.COMMAND_BLOCK_UPDATE_PACKET, CommandBlockUpdatePacket.class, CommandBlockUpdatePacket::new)
                .registerPacket(ProtocolInfo.COMMAND_OUTPUT_PACKET, CommandOutputPacket.class, CommandOutputPacket::new)
                .registerPacket(ProtocolInfo.UPDATE_TRADE_PACKET, UpdateTradePacket.class, UpdateTradePacket::new)
                .registerPacket(ProtocolInfo.SET_DISPLAY_OBJECTIVE_PACKET, SetDisplayObjectivePacket.class, SetDisplayObjectivePacket::new)
                .registerPacket(ProtocolInfo.SET_SCORE_PACKET, SetScorePacket.class, SetScorePacket::new)
                .registerPacket(ProtocolInfo.MOVE_ENTITY_DELTA_PACKET, MoveEntityDeltaPacket.class, MoveEntityDeltaPacket::new)
                .registerPacket(ProtocolInfo.SET_LOCAL_PLAYER_AS_INITIALIZED_PACKET, SetLocalPlayerAsInitializedPacket.class, SetLocalPlayerAsInitializedPacket::new)
                .registerPacket(ProtocolInfo.NETWORK_STACK_LATENCY_PACKET, NetworkStackLatencyPacket.class, NetworkStackLatencyPacket::new)
                .registerPacket(ProtocolInfo.UPDATE_SOFT_ENUM_PACKET, UpdateSoftEnumPacket.class, UpdateSoftEnumPacket::new)
                .registerPacket(ProtocolInfo.NETWORK_CHUNK_PUBLISHER_UPDATE_PACKET, NetworkChunkPublisherUpdatePacket.class, NetworkChunkPublisherUpdatePacket::new)
                .registerPacket(ProtocolInfo.AVAILABLE_ENTITY_IDENTIFIERS_PACKET, AvailableEntityIdentifiersPacket.class, AvailableEntityIdentifiersPacket::new)
                .registerPacket(ProtocolInfo.LEVEL_SOUND_EVENT_PACKET_V2, LevelSoundEventPacket.class, LevelSoundEventPacket::new)
                .registerPacket(ProtocolInfo.SPAWN_PARTICLE_EFFECT_PACKET, SpawnParticleEffectPacket.class, SpawnParticleEffectPacket::new)
                .registerPacket(ProtocolInfo.BIOME_DEFINITION_LIST_PACKET, BiomeDefinitionListPacket.class, BiomeDefinitionListPacket::new)
                .registerPacket(ProtocolInfo.LEVEL_SOUND_EVENT_PACKET, LevelSoundEventPacket.class, LevelSoundEventPacket::new)
                .registerPacket(ProtocolInfo.LEVEL_EVENT_GENERIC_PACKET, LevelEventGenericPacket.class, LevelEventGenericPacket::new)
                .registerPacket(ProtocolInfo.LECTERN_UPDATE_PACKET, LecternUpdatePacket.class, LecternUpdatePacket::new)
                .registerPacket(ProtocolInfo.VIDEO_STREAM_CONNECT_PACKET, VideoStreamConnectPacket.class, VideoStreamConnectPacket::new)
                .registerPacket(ProtocolInfo.CLIENT_CACHE_STATUS_PACKET, ClientCacheStatusPacket.class, ClientCacheStatusPacket::new)
                .registerPacket(ProtocolInfo.MAP_CREATE_LOCKED_COPY_PACKET, MapCreateLockedCopyPacket.class, MapCreateLockedCopyPacket::new)
                .registerPacket(ProtocolInfo.ON_SCREEN_TEXTURE_ANIMATION_PACKET, OnScreenTextureAnimationPacket.class, OnScreenTextureAnimationPacket::new)
                .registerPacket(ProtocolInfo.COMPLETED_USING_ITEM_PACKET, CompletedUsingItemPacket.class, CompletedUsingItemPacket::new)
                .registerPacket(ProtocolInfo.NETWORK_SETTINGS_PACKET, NetworkSettingsPacket.class, NetworkSettingsPacket::new)
                .registerPacket(ProtocolInfo.CODE_BUILDER_PACKET, CodeBuilderPacket.class, CodeBuilderPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_AUTH_INPUT_PACKET, PlayerAuthInputPacket.class, PlayerAuthInputPacket::new)
                .registerPacket(ProtocolInfo.CREATIVE_CONTENT_PACKET, CreativeContentPacket.class, CreativeContentPacket::new)
                .registerPacket(ProtocolInfo.DEBUG_INFO_PACKET, DebugInfoPacket.class, DebugInfoPacket::new)
                .registerPacket(ProtocolInfo.EMOTE_LIST_PACKET, EmoteListPacket.class, EmoteListPacket::new)
                .registerPacket(ProtocolInfo.PACKET_VIOLATION_WARNING_PACKET, PacketViolationWarningPacket.class, PacketViolationWarningPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_ARMOR_DAMAGE_PACKET, PlayerArmorDamagePacket.class, PlayerArmorDamagePacket::new)
                .registerPacket(ProtocolInfo.PLAYER_ENCHANT_OPTIONS_PACKET, PlayerEnchantOptionsPacket.class, PlayerEnchantOptionsPacket::new)
                .registerPacket(ProtocolInfo.UPDATE_PLAYER_GAME_TYPE_PACKET, UpdatePlayerGameTypePacket.class, UpdatePlayerGameTypePacket::new)
                .registerPacket(ProtocolInfo.UPDATE_ABILITIES_PACKET, UpdateAbilitiesPacket.class, UpdateAbilitiesPacket::new)
                .registerPacket(ProtocolInfo.DIMENSION_DATA_PACKET, DimensionDataPacket.class, DimensionDataPacket::new)
                .registerPacket(ProtocolInfo.REQUEST_ABILITY_PACKET, RequestAbilityPacket.class, RequestAbilityPacket::new)
                .registerPacket(ProtocolInfo.UPDATE_ADVENTURE_SETTINGS_PACKET, UpdateAdventureSettingsPacket.class, UpdateAdventureSettingsPacket::new)
                .registerPacket(ProtocolInfo.DEATH_INFO_PACKET, DeathInfoPacket.class, DeathInfoPacket::new)
                .registerPacket(ProtocolInfo.EMOTE_PACKET, EmotePacket.class, EmotePacket::new)
                .registerPacket(ProtocolInfo.ANIMATE_ENTITY_PACKET, AnimateEntityPacket.class, AnimateEntityPacket::new)
                .registerPacket(ProtocolInfo.PLAYER_FOG_PACKET, PlayerFogPacket.class, PlayerFogPacket::new)
                .registerPacket(ProtocolInfo.ITEM_COMPONENT_PACKET, ItemComponentPacket.class, ItemComponentPacket::new)
                .registerPacket(ProtocolInfo.FILTER_TEXT_PACKET, FilterTextPacket.class, FilterTextPacket::new)
                .registerPacket(ProtocolInfo.SYNC_ENTITY_PROPERTY_PACKET, SyncEntityPropertyPacket.class, SyncEntityPropertyPacket::new)
                .registerPacket(ProtocolInfo.NPC_DIALOGUE_PACKET, NPCDialoguePacket.class, NPCDialoguePacket::new)
                .registerPacket(ProtocolInfo.TOAST_REQUEST_PACKET, ToastRequestPacket.class, ToastRequestPacket::new)
                .registerPacket(ProtocolInfo.REQUEST_NETWORK_SETTINGS_PACKET, RequestNetworkSettingsPacket.class, RequestNetworkSettingsPacket::new)
                .registerPacket(ProtocolInfo.UPDATE_CLIENT_INPUT_LOCKS, UpdateClientInputLocksPacket.class, UpdateClientInputLocksPacket::new)
                .registerPacket(ProtocolInfo.CAMERA_PRESETS_PACKET, CameraPresetsPacket.class, CameraPresetsPacket::new)
                .registerPacket(ProtocolInfo.SUB_CHUNK_PACKET, SubChunkPacket.class, SubChunkPacket::new)

                .registerPacket(ProtocolInfo.CAMERA_INSTRUCTION_PACKET, CameraInstructionPacket.class, CameraInstructionPacket::new)
                .registerPacket(ProtocolInfo.TRIM_DATA_PACKET, TrimDataPacket.class, TrimDataPacket::new)
                .registerPacket(ProtocolInfo.OPEN_SIGN_PACKET, OpenSignPacket.class, OpenSignPacket::new)
                .registerPacket(ProtocolInfo.AGENT_ANIMATION_PACKET, AgentAnimationPacket.class, AgentAnimationPacket::new)
                .registerPacket(ProtocolInfo.REFRESH_ENTITLEMENTS_PACKET, RefreshEntitlementsPacket.class, RefreshEntitlementsPacket::new)
                .registerPacket(ProtocolInfo.TOGGLE_CRAFTER_SLOT_REQUEST_PACKET, ToggleCrafterSlotRequestPacket.class, ToggleCrafterSlotRequestPacket::new)
                .registerPacket(ProtocolInfo.SET_PLAYER_INVENTORY_OPTIONS_PACKET, SetPlayerInventoryOptionsPacket.class, SetPlayerInventoryOptionsPacket::new)
                .registerPacket(ProtocolInfo.SET_HUD_PACKET, SetHudPacket.class, SetHudPacket::new)
                .registerPacket(ProtocolInfo.AWARD_ACHIEVEMENT_PACKET, AwardAchievementPacket.class, AwardAchievementPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_CLOSE_FORM_PACKET, ClientboundCloseFormPacket.class, ClientboundCloseFormPacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_LOADING_SCREEN_PACKET, ServerboundLoadingScreenPacket.class, ServerboundLoadingScreenPacket::new)
                .registerPacket(ProtocolInfo.JIGSAW_STRUCTURE_DATA_PACKET, JigsawStructureDataPacket.class, JigsawStructureDataPacket::new)
                .registerPacket(ProtocolInfo.CURRENT_STRUCTURE_FEATURE_PACKET, CurrentStructureFeaturePacket.class, CurrentStructureFeaturePacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_DIAGNOSTICS_PACKET, ServerboundDiagnosticsPacket.class, ServerboundDiagnosticsPacket::new)
                .registerPacket(ProtocolInfo.CAMERA_AIM_ASSIST_PACKET, CameraAimAssistPacket.class, CameraAimAssistPacket::new)
                .registerPacket(ProtocolInfo.CONTAINER_REGISTRY_CLEANUP_PACKET, ContainerRegistryCleanupPacket.class, ContainerRegistryCleanupPacket::new)
                .registerPacket(ProtocolInfo.MOVEMENT_EFFECT_PACKET, MovementEffectPacket.class, MovementEffectPacket::new)
                .registerPacket(ProtocolInfo.SET_MOVEMENT_AUTHORITY_PACKET, SetMovementAuthorityPacket.class, SetMovementAuthorityPacket::new)
                .registerPacket(ProtocolInfo.CAMERA_AIM_ASSIST_PRESETS_PACKET, CameraAimAssistPresetsPacket.class, CameraAimAssistPresetsPacket::new)
                .registerPacket(ProtocolInfo.SERVER_SCRIPT_DEBUG_DRAWER_PACKET, ServerScriptDebugDrawerPacket.class, ServerScriptDebugDrawerPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_DATA_STORE_PACKET, ClientboundDataStorePacket.class, ClientboundDataStorePacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_DATA_STORE_PACKET, ServerboundDataStorePacket.class, ServerboundDataStorePacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_DATA_DRIVEN_UI_SHOW_SCREEN_PACKET, ClientboundDataDrivenUIShowScreenPacket.class, ClientboundDataDrivenUIShowScreenPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_DATA_DRIVEN_UI_CLOSE_ALL_SCREENS_PACKET, ClientboundDataDrivenUICloseAllScreensPacket.class, ClientboundDataDrivenUICloseAllScreensPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_DATA_DRIVEN_UI_RELOAD_PACKET, ClientboundDataDrivenUIReloadPacket.class, ClientboundDataDrivenUIReloadPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_TEXTURE_SHIFT_PACKET, ClientboundTextureShiftPacket.class, ClientboundTextureShiftPacket::new)
                .registerPacket(ProtocolInfo.VOXEL_SHAPES_PACKET, VoxelShapesPacket.class, VoxelShapesPacket::new)
                .registerPacket(ProtocolInfo.CAMERA_SPLINE_PACKET, CameraSplinePacket.class, CameraSplinePacket::new)
                .registerPacket(ProtocolInfo.CAMERA_AIM_ASSIST_ACTOR_PRIORITY_PACKET, CameraAimAssistActorPriorityPacket.class, CameraAimAssistActorPriorityPacket::new)
                // v944 packets
                .registerPacket(ProtocolInfo.RESOURCE_PACKS_READY_FOR_VALIDATION_PACKET, ResourcePacksReadyForValidationPacket.class, ResourcePacksReadyForValidationPacket::new)
                .registerPacket(ProtocolInfo.LOCATOR_BAR_PACKET, LocatorBarPacket.class, LocatorBarPacket::new)
                .registerPacket(ProtocolInfo.PARTY_CHANGED_PACKET, PartyChangedPacket.class, PartyChangedPacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_DATA_DRIVEN_SCREEN_CLOSED_PACKET, ServerboundDataDrivenScreenClosedPacket.class, ServerboundDataDrivenScreenClosedPacket::new)
                .registerPacket(ProtocolInfo.SYNC_WORLD_CLOCKS_PACKET, SyncWorldClocksPacket.class, SyncWorldClocksPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_ATTRIBUTE_LAYER_SYNC_PACKET, ClientboundAttributeLayerSyncPacket.class, ClientboundAttributeLayerSyncPacket::new)
                // v975 packets
                .registerPacket(ProtocolInfo.SERVER_STORE_INFO_PACKET, ServerStoreInfoPacket.class, ServerStoreInfoPacket::new)
                .registerPacket(ProtocolInfo.SERVER_PRESENCE_INFO_PACKET, ServerPresenceInfoPacket.class, ServerPresenceInfoPacket::new)
                // v1001 packets
                .registerPacket(ProtocolInfo.CLIENTBOUND_UPDATE_SOUND_DATA_PACKET, ClientboundUpdateSoundDataPacket.class, ClientboundUpdateSoundDataPacket::new)
                .registerPacket(ProtocolInfo.SEND_PARTY_DESTINATION_COOKIE_PACKET, SendPartyDestinationCookiePacket.class, SendPartyDestinationCookiePacket::new)
                .registerPacket(ProtocolInfo.PARTY_DESTINATION_COOKIE_RESPONSE_PACKET, PartyDestinationCookieResponsePacket.class, PartyDestinationCookieResponsePacket::new)
                // v2225 packets
                .registerPacket(ProtocolInfo.CLIENTBOUND_MATCHMAKING_STATE_PACKET, ClientboundMatchmakingStatePacket.class, ClientboundMatchmakingStatePacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_STONECUTTER_SET_RECIPE_PACKET, ServerboundStonecutterSetRecipePacket.class, ServerboundStonecutterSetRecipePacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_STONECUTTER_SET_RECIPE_PACKET, ClientboundStonecutterSetRecipePacket.class, ClientboundStonecutterSetRecipePacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_MATCHMAKING_CANCEL_PACKET, ServerboundMatchmakingCancelPacket.class, ServerboundMatchmakingCancelPacket::new)
                .registerPacket(ProtocolInfo.SET_PASSENGER_OF_BLOCK_PACKET, SetPassengerOfBlockPacket.class, SetPassengerOfBlockPacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_CURSOR_ITEM_DRAG_PACKET, ServerboundCursorItemDragPacket.class, ServerboundCursorItemDragPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_PLAY_AUDIO_CONTENT_PACKET, ClientboundPlayAudioContentPacket.class, ClientboundPlayAudioContentPacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_REGISTER_AUDIO_CONTENT_PACKET, ServerboundRegisterAudioContentPacket.class, ServerboundRegisterAudioContentPacket::new)
                // v2259 packets
                .registerPacket(ProtocolInfo.CHAT_PACKET, ChatPacket.class, ChatPacket::new)
                .registerPacket(ProtocolInfo.SERVERBOUND_REQUEST_ONLINE_MUSIC_PLAYBACK_PACKET, ServerboundRequestOnlineMusicPlaybackPacket.class, ServerboundRequestOnlineMusicPlaybackPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_ONLINE_MUSIC_PLAYBACK_RESPONSE_PACKET, ClientboundOnlineMusicPlaybackResponsePacket.class, ClientboundOnlineMusicPlaybackResponsePacket::new)
                .registerPacket(ProtocolInfo.PLAYER_TOGGLE_ARMOR_VISIBILITY_REQUEST_PACKET, PlayerToggleArmorVisibilityRequestPacket.class, PlayerToggleArmorVisibilityRequestPacket::new)
                .registerPacket(ProtocolInfo.CLIENTBOUND_MUSIC_PLAYBACK_FAILURE_PACKET, ClientboundMusicPlaybackFailurePacket.class, ClientboundMusicPlaybackFailurePacket::new)
                .registerPacket(ProtocolInfo.VIRTUAL_CONTAINER_OPEN_PACKET, VirtualContainerOpenPacket.class, VirtualContainerOpenPacket::new)
                .registerPacket(ProtocolInfo.VIRTUAL_CONTAINER_CLOSE_PACKET, VirtualContainerClosePacket.class, VirtualContainerClosePacket::new)
                .build();

        this.packetPoolCurrent = this.packetPool.toBuilder()
                .protocolVersion(ProtocolInfo.CURRENT_PROTOCOL)
                .minecraftVersion(ProtocolInfo.MINECRAFT_VERSION)
                .deregisterPacket(ProtocolInfo.PLAYER_INPUT_PACKET)
                .deregisterPacket(ProtocolInfo.RIDER_JUMP_PACKET)
                .registerPacket(ProtocolInfo.PLAYER_LOCATIONS_PACKET, PlayerLocationPacket.class, PlayerLocationPacket::new)
                .build();
    }

    @AllArgsConstructor
    @Data
    public static class NetWorkStatisticData {
        private long upload;
        private long download;
    }
}
