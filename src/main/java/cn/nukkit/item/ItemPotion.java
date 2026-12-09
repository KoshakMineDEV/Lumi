package cn.nukkit.item;

import cn.nukkit.Player;
import cn.nukkit.entity.effect.PotionType;
import cn.nukkit.event.player.PlayerItemConsumeEvent;
import cn.nukkit.level.vibration.VanillaVibrationTypes;
import cn.nukkit.level.vibration.VibrationEvent;
import cn.nukkit.math.Vector3;
import cn.nukkit.network.protocol.ProtocolInfo;

import javax.annotation.Nullable;

public class ItemPotion extends Item {

    public ItemPotion() {
        this(0, 1);
    }

    public ItemPotion(Integer meta) {
        this(meta, 1);
    }

    public ItemPotion(Integer meta, int count) {
        super(POTION, meta, count, "Potion");
        this.updateName();
    }

    @Override
    public void setDamage(Integer meta) {
        super.setDamage(meta);
        this.updateName();
    }

    private void updateName() {
        PotionType potion = this.getPotion();
        if (PotionType.WATER.equals(potion)) {
            name = buildName(potion, "Bottle", true);
        } else {
            name = buildName(potion, "Potion", true);
        }
    }

    private static String buildName(PotionType potion, String type, boolean includeLevel) {
        return switch (potion.stringId()) {
            case "minecraft:water" -> "Water " + type;
            case "minecraft:mundane", "minecraft:long_mundane" -> "Mundane " + type;
            case "minecraft:thick" -> "Thick " + type;
            case "minecraft:awkward" -> "Awkward " + type;
            case "minecraft:turtle_master", "minecraft:long_turtle_master", "minecraft:strong_turtle_master" -> {
                String name = type + " of the Turtle Master";
                if (!includeLevel) {
                    yield name;
                }

                if (potion.level() <= 1) {
                    yield name;
                }

                yield name + " " + potion.getRomanLevel();
            }
            default -> {
                String finalName = potion.name();
                if (finalName.isEmpty()) {
                    finalName = type;
                } else {
                    finalName = type + " of " + finalName;
                }
                if (includeLevel && potion.level() > 1) {
                    finalName += " " + potion.getRomanLevel();
                }
                yield finalName;
            }
        };
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean onClickAir(Player player, Vector3 directionVector) {
        return true;
    }

    @Override
    public boolean onUse(Player player, int ticksUsed) {
        if (ticksUsed < 31) {
            return false;
        }
        PlayerItemConsumeEvent consumeEvent = new PlayerItemConsumeEvent(player, this);
        if (!consumeEvent.call()) {
            return false;
        }
        PotionType potion = PotionType.get(this.getDamage());

        player.level.getVibrationManager().callVibrationEvent(new VibrationEvent(player, player.getLocation(), VanillaVibrationTypes.DRINKING));

        if (player.isAdventure() || player.isSurvival()) {
            --this.count;
            player.getInventory().setItemInHand(this);
            player.getInventory().addItem(new ItemGlassBottle());
        }

        if (potion != null) {
            potion.applyEffects(player, false, 1);
        }
        return true;
    }

    @Override
    public boolean canRelease() {
        return true;
    }

    public @Nullable PotionType getPotion() {
        return PotionType.get(getDamage());
    }

    public static ItemPotion fromPotion(PotionType potion) {
        return new ItemPotion(potion.id());
    }

    @Override
    public boolean isSupportedOn(int protocolId) {
        return isPotionMetaSupported(this.getDamage(), protocolId);
    }

    static boolean isPotionMetaSupported(int meta, int protocol) {
        if (meta <= PotionType.SLOWNESS_STRONG.id()) {
            return true;
        }
        if (meta <= PotionType.INFESTED.id()) {
            return protocol >= ProtocolInfo.v1_21_0;
        }
        return meta <= PotionType.FREEZING_LONG.id() && protocol >= ProtocolInfo.v1_26_70;
    }
}
