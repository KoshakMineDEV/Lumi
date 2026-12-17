package cn.nukkit.entity.data.property;

import cn.nukkit.nbt.NBTIO;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.nbt.tag.StringTag;
import cn.nukkit.nbt.tag.Tag;
import cn.nukkit.network.protocol.ProtocolInfo;
import cn.nukkit.network.protocol.SyncEntityPropertyPacket;

import java.io.IOException;
import java.util.*;

/**
 * @author Peng_Lx
 */
public abstract class EntityProperty {
    
    private static final String PLAYER_KEY = "minecraft:player";
    private static final String PROPERTIES_KEY = "properties";

    private static final Map<String, List<EntityProperty>> entityPropertyMap = new HashMap<>();
    private static List<SyncEntityPropertyPacket> packetCache = List.of();
    private static List<SyncEntityPropertyPacket> packetCache2259 = List.of();
    private static CompoundTag vanillaProperties2259;
    private static CompoundTag playerPropertyCache = new CompoundTag("");

    private final String identifier;

    public EntityProperty(String identifier) {
        this.identifier = identifier;
    }

    public static void init() {
        try (var stream = EntityProperty.class.getClassLoader().getResourceAsStream("gamedata/entity/entity_properties.nbt")) {
            CompoundTag root = NBTIO.readCompressed(stream);
            root.getTags().values().forEach(uncast -> {
                if(uncast instanceof CompoundTag tag) {
                    ListTag<CompoundTag> properties = tag.getList("properties", CompoundTag.class);
                    for(CompoundTag property : properties.getAll()) {
                        String name = property.getString("name");
                        int type = property.getInt("type");
                        EntityProperty data = switch (type) {
                            case 0 -> new IntEntityProperty(name, property.getInt("min"), property.getInt("max"), property.getInt("min"));
                            case 1 -> new FloatEntityProperty(name, property.getInt("min"), property.getInt("max"), property.getInt("min"));
                            case 2 -> new BooleanEntityProperty(name, false);
                            case 3 -> {
                                List<String> enums = new ArrayList<>();
                                for(StringTag entry : property.getList("enum", StringTag.class).getAll()) {
                                    enums.add(entry.data);
                                }
                                yield new EnumEntityProperty(name, enums.toArray(String[]::new), enums.get(0));
                            }
                            default -> throw new IllegalArgumentException("Unknown EntityProperty type " + type);
                        };
                        register(tag.getString("type"), data);
                    }
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try (var stream = EntityProperty.class.getClassLoader()
                .getResourceAsStream("gamedata/entity/entity_properties_2259.nbt")) {
            vanillaProperties2259 = NBTIO.readCompressed(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load entity properties for protocol 2259", e);
        }
    }

    public static boolean register(String entityIdentifier, EntityProperty property) {
        List<EntityProperty> entityProperties = entityPropertyMap.getOrDefault(entityIdentifier, new ArrayList<>());
        for (EntityProperty entityProperty : entityProperties) {
            if (Objects.equals(entityProperty.identifier, property.identifier)) return false;
        }
        entityProperties.add(property);
        entityPropertyMap.put(entityIdentifier, entityProperties);
        return true;
    }

    public static void buildPacket() {
        List<SyncEntityPropertyPacket> packetList = new ArrayList<>();
        Map<String, CompoundTag> properties2259 = new LinkedHashMap<>();
        if (vanillaProperties2259 != null) {
            for (Tag entry : vanillaProperties2259.getTags().values()) {
                if (entry instanceof CompoundTag tag) {
                    properties2259.put(tag.getString("type"), tag.clone());
                }
            }
        }
        for (Map.Entry<String, List<EntityProperty>> entry : entityPropertyMap.entrySet()) {
            ListTag<CompoundTag> listProperty = buildPropertyList(entry.getValue());
            CompoundTag nbt = new CompoundTag().putList(PROPERTIES_KEY, listProperty).putString("type", entry.getKey());
            SyncEntityPropertyPacket packet = new SyncEntityPropertyPacket();
            packet.setData(nbt);
            packetList.add(packet);

            CompoundTag vanilla = properties2259.putIfAbsent(entry.getKey(), nbt);
            if (vanilla != null) {
                Map<String, CompoundTag> vanillaByName = new LinkedHashMap<>();
                for (CompoundTag property : vanilla.getList(PROPERTIES_KEY, CompoundTag.class).getAll()) {
                    vanillaByName.put(property.getString("name"), property);
                }
                ListTag<CompoundTag> merged = new ListTag<>();
                // Keep the indices assigned to the properties registered on the server.
                for (CompoundTag property : listProperty.getAll()) {
                    CompoundTag definition = vanillaByName.remove(property.getString("name"));
                    merged.add(definition == null ? property : definition);
                }
                vanillaByName.values().forEach(merged::add);
                vanilla.putList(PROPERTIES_KEY, merged);
            }
        }
        packetCache = packetList;
        packetCache2259 = properties2259.values().stream().map(nbt -> {
            SyncEntityPropertyPacket packet = new SyncEntityPropertyPacket();
            packet.setData(nbt);
            return packet;
        }).toList();
    }

    public static void buildPlayerProperty() {
        List<EntityProperty> properties = entityPropertyMap.get(PLAYER_KEY);
        if (properties == null) {
            playerPropertyCache = new CompoundTag("");
            return;
        }
        ListTag<CompoundTag> listProperty = buildPropertyList(properties);
        playerPropertyCache = new CompoundTag().putList(PROPERTIES_KEY, listProperty).putString("type", PLAYER_KEY);
    }

    public static List<SyncEntityPropertyPacket> getPacketCache() {
        return packetCache;
    }

    public static List<SyncEntityPropertyPacket> getPacketCache(int protocol) {
        return protocol >= ProtocolInfo.v1_26_70 ? packetCache2259 : packetCache;
    }

    public static CompoundTag getPlayerPropertyCache() {
        return playerPropertyCache;
    }

    public static List<EntityProperty> getEntityProperty(String identifier) {
        return entityPropertyMap.getOrDefault(identifier, new ArrayList<>());
    }

    public String getIdentifier() {
        return identifier;
    }

    public abstract void populateTag(CompoundTag tag);

    private static ListTag<CompoundTag> buildPropertyList(List<EntityProperty> properties) {
        ListTag<CompoundTag> listProperty = new ListTag<>();
        for (EntityProperty entityProperty : properties) {
            CompoundTag propertyTag = new CompoundTag();
            propertyTag.putString("name", entityProperty.getIdentifier());
            entityProperty.populateTag(propertyTag);
            listProperty.add(propertyTag);
        }
        return listProperty;
    }
}
