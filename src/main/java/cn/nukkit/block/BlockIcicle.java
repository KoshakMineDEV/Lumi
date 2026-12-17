package cn.nukkit.block;

import cn.nukkit.block.customblock.properties.BlockProperties;
import cn.nukkit.block.customblock.properties.BooleanBlockProperty;
import cn.nukkit.block.customblock.properties.EnumBlockProperty;
import cn.nukkit.block.data.BlockColor;
import cn.nukkit.block.properties.enums.DripstoneThickness;
import cn.nukkit.event.block.BlockFallEvent;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;
import cn.nukkit.level.Level;
import cn.nukkit.math.AxisAlignedBB;
import cn.nukkit.math.BlockFace;
import cn.nukkit.math.SimpleAxisAlignedBB;
import cn.nukkit.nbt.tag.CompoundTag;

public class BlockIcicle extends BlockPointedDripstone {

    private static final BooleanBlockProperty ATTACHED = new BooleanBlockProperty("attached_bit", false);
    private static final BooleanBlockProperty HANGING = new BooleanBlockProperty("hanging", false);
    private static final EnumBlockProperty<DripstoneThickness> THICKNESS =
            new EnumBlockProperty<>("dripstone_thickness", false, DripstoneThickness.class);
    private static final BlockProperties PROPERTIES = new BlockProperties(ATTACHED, HANGING, THICKNESS);

    public BlockIcicle() {
        this(0);
    }

    public BlockIcicle(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return ICICLE;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.ICICLE;
    }

    @Override
    public String getName() {
        return "Icicle";
    }

    @Override
    public BlockProperties getBlockProperties() {
        return PROPERTIES;
    }

    @Override
    public double getHardness() {
        return 0.5;
    }

    @Override
    public double getResistance() {
        return 0.5;
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_PICKAXE;
    }

    @Override
    public BlockColor getColor() {
        return BlockColor.ICE_BLOCK_COLOR;
    }

    @Override
    public boolean isTransparent() {
        return true;
    }

    @Override
    protected AxisAlignedBB recalculateBoundingBox() {
        double radius = switch (this.getThickness()) {
            case TIP, MERGE -> 2 / 16.0;
            case FRUSTUM -> 3 / 16.0;
            case MIDDLE -> 4 / 16.0;
            case BASE -> 6 / 16.0;
        };
        return new SimpleAxisAlignedBB(
                this.x + 0.5 - radius, this.y, this.z + 0.5 - radius,
                this.x + 0.5 + radius, this.y + 1, this.z + 0.5 + radius);
    }

    public boolean isAttached() {
        return this.getBooleanValue(ATTACHED);
    }

    @Override
    protected void setTipBlock(int x, int y, int z, boolean hanging) {
        this.updateAttachment(x, y, z, hanging);
        super.setTipBlock(x, y, z, hanging);
    }

    @Override
    protected void setMergeBlock(int x, int y, int z, boolean hanging) {
        this.updateAttachment(x, y, z, hanging);
        super.setMergeBlock(x, y, z, hanging);
    }

    @Override
    protected void setBlockThicknessStateAt(int x, int y, int z, boolean hanging, DripstoneThickness thickness) {
        this.updateAttachment(x, y, z, hanging);
        super.setBlockThicknessStateAt(x, y, z, hanging, thickness);
    }

    private void updateAttachment(int x, int y, int z, boolean hanging) {
        Block support = this.level.getBlock(x, y + (hanging ? 1 : -1), z);
        this.setBooleanValue(ATTACHED, !(support instanceof BlockIcicle) && Block.canConnectToFullSolid(support));
    }

    @Override
    public int onUpdate(int type) {
        if (type == Level.BLOCK_UPDATE_RANDOM && !this.isAttached() && this.canMelt(this)) {
            if (this.isHanging()) {
                if (new BlockFallEvent(this).call()) {
                    this.drop(new CompoundTag().putBoolean("BreakOnGround", true));
                }
            } else {
                this.level.useBreakOn(this);
            }
            return type;
        }
        return super.onUpdate(type);
    }

    @Override
    public void grow() {
        if (!this.isHanging() || this.getLevelBlockAtLayer(1).isWater() || this.canMelt(this)) {
            return;
        }
        Block below = this.down();
        if (!below.isAir() || this.canMelt(below)) {
            return;
        }
        for (int height = 1; height < 5; height++) {
            Block support = this.getSide(BlockFace.UP, height);
            if (support.getId() == PACKED_ICE) {
                super.grow();
                return;
            }
            if (!(support instanceof BlockIcicle above) || !above.isHanging()) {
                return;
            }
        }
    }

    private boolean canMelt(Block block) {
        return this.level.getDimension() == Level.DIMENSION_NETHER
                || this.level.getBlockLightAt(block.getFloorX(), block.getFloorY(), block.getFloorZ()) >= 5;
    }
}
