package cn.nukkit.network.protocol.types;

import cn.nukkit.network.protocol.ProtocolInfo;

public enum PlayerActionType {

    START_DESTROY_BLOCK,
    ABORT_DESTROY_BLOCK,
    STOP_DESTROY_BLOCK,
    GET_UPDATED_BLOCK,
    DROP_ITEM,
    START_SLEEPING,
    STOP_SLEEPING,
    RESPAWN,
    START_JUMP,
    START_SPRINTING,
    STOP_SPRINTING,
    START_SNEAKING,
    STOP_SNEAKING,
    CREATIVE_DESTROY_BLOCK,
    CHANGE_DIMENSION_ACK,
    START_GLIDING,
    STOP_GLIDING,
    DENY_DESTROY_BLOCK,
    CRACK_BLOCK,
    CHANGE_SKIN,
    UPDATED_ENCHANTING_SEED,
    START_SWIMMING,
    STOP_SWIMMING,
    /**
     * @deprecated since v729
     */
    START_SPIN_ATTACK,
    STOP_SPIN_ATTACK,
    INTERACT_WITH_BLOCK,
    PREDICT_DESTROY_BLOCK,
    CONTINUE_DESTROY_BLOCK,
    START_ITEM_USE_ON,
    STOP_ITEM_USE_ON,
    /**
     * @since v567
     */
    HANDLED_TELEPORT,
    /**
     * @since v594
     */
    MISSED_SWING,
    /**
     * @since v594
     */
    START_CRAWLING,
    /**
     * @since v594
     */
    STOP_CRAWLING,
    /**
     * @since v618
     */
    START_FLYING,
    /**
     * @since v618
     */
    STOP_FLYING,
    /**
     * @since v622
     */
    RECEIVED_SERVER_DATA,
    /**
     * @since v748
     */
    START_USING_ITEM,
    /**
     * @since v2168 1.26.40
     */
    INTERNAL_UPDATE,
    SWAP_OFFHAND;

    private static final PlayerActionType[] VALUES = values();

    public static PlayerActionType from(int id) {
        return VALUES[id];
    }

    public static PlayerActionType fromOrNull(int id, int protocol) {
        PlayerActionType action = fromOrNull(id);
        if (action == SWAP_OFFHAND) {
            return null;
        }
        return action == INTERNAL_UPDATE && protocol >= ProtocolInfo.v1_26_70 ? SWAP_OFFHAND : action;
    }

    public static PlayerActionType fromOrNull(int id) {
        if (id >= 0 && id < VALUES.length) {
            return VALUES[id];
        }
        return null;
    }
}
