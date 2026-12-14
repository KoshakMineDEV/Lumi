package cn.nukkit.level.format.leveldb.updater;

import org.cloudburstmc.blockstateupdater.BlockStateUpdater;
import org.cloudburstmc.blockstateupdater.util.tagupdater.CompoundTagUpdaterContext;

public final class BlockStateUpdater_1_26_70 implements BlockStateUpdater {

    public static final BlockStateUpdater INSTANCE = new BlockStateUpdater_1_26_70();

    @Override
    public void registerUpdaters(CompoundTagUpdaterContext context) {
        context.addUpdater(1, 26, 70, true)
                .match("name", "minecraft:scaffolding")
                .visit("states")
                .tryAdd("bottom", (byte) 0);

        for (String name : new String[]{"minecraft:powered_repeater", "minecraft:unpowered_repeater"}) {
            context.addUpdater(1, 26, 70, true)
                    .match("name", name)
                    .visit("states")
                    .tryAdd("locked", (byte) 0);
        }
    }
}
