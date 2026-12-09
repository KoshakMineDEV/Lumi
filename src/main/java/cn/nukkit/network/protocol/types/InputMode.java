package cn.nukkit.network.protocol.types;

import cn.nukkit.network.protocol.ProtocolInfo;

public enum InputMode {

    UNDEFINED(0),
    MOUSE(1),
    TOUCH(2),
    GAME_PAD(3),
    MOTION_CONTROLLER(4),
    COUNT(5),
    GAME_PAD_AND_MOUSE(5);

    private final int ordinal;

    private static final InputMode[] VALUES = values();

    InputMode(int ordinal) {
        this.ordinal = ordinal;
    }

    public int getOrdinal() {
        return ordinal;
    }

    public int getOrdinal(int protocol) {
        return this == COUNT && protocol >= ProtocolInfo.v1_26_70 ? 6 : this.ordinal;
    }

    public static InputMode fromOrdinal(int ordinal) {
        return fromOrdinal(ordinal, ProtocolInfo.v1_26_60);
    }

    public static InputMode fromOrdinal(int ordinal, int protocol) {
        if (protocol >= ProtocolInfo.v1_26_70) {
            return switch (ordinal) {
                case 4 -> UNDEFINED;
                case 5 -> GAME_PAD_AND_MOUSE;
                case 6 -> COUNT;
                default -> ordinal >= 0 && ordinal <= GAME_PAD.ordinal ? VALUES[ordinal] : UNDEFINED;
            };
        }
        return ordinal >= 0 && ordinal <= COUNT.ordinal ? VALUES[ordinal] : UNDEFINED;
    }
}
