package io.github.tblggamin.combatated.client.shield_indicator;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCatalog;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A line box around the shield of other players: one color while a hit lands, another while the shield blocks. */
public final class ShieldIndicator implements Feature<ShieldIndicator.Options> {
    /**
     * Options of the shield indicator.
     *
     * @param showOwn whether your own shield gets the box too, in third person
     * @param maxDistance blocks beyond which a shield gets no box
     */
    public record Options(boolean showOwn, float maxDistance) {}

    public static final Option.Toggle SHOW_OWN = FeatureOptions.toggle("showOwn", false);
    public static final Option.FloatRange MAX_DISTANCE =
            FeatureOptions.floatRange("maxDistance", 1.0F, 256.0F, 1.0F, 32.0F);

    public static final OptionSet<Options> OPTIONS =
            OptionSet.of(values -> new Options(values.get(SHOW_OWN), values.get(MAX_DISTANCE)), SHOW_OWN, MAX_DISTANCE);

    // The plate of ShieldModel.createLayer in model space: origin (-6, -11, -2), size (12, 22, 1), in 1/16 block.
    private static final VoxelShape PLATE = Shapes.box(-0.375, -0.6875, -0.125, 0.375, 0.6875, -0.0625);

    private static int hitColor;
    private static int blockedColor;
    private static float lineScale;
    private static double maxDistanceSq;
    private static boolean showOwn;
    // Outline color of the shield being drawn right now, 0 while there is none.
    private static int pending;

    private final Theme theme;

    public ShieldIndicator(Theme theme) {
        this.theme = theme;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.SHIELD_INDICATOR;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        hitColor = theme.good();
        blockedColor = theme.bad();
        lineScale = theme.lineWidth();
        double maxDistance = options.maxDistance();
        maxDistanceSq = maxDistance * maxDistance;
        showOwn = options.showOwn();
    }

    /** Called by the held item mixin before an item in hand is drawn; sets the outline color if it is a shield. */
    public static void begin(ArmedEntityRenderState state, ItemStack stack, HumanoidArm arm) {
        pending = 0;
        if (!(state instanceof AvatarRenderState avatar) || avatar.distanceToCameraSq > maxDistanceSq) {
            return;
        }
        BlocksAttacks blocks = stack.get(DataComponents.BLOCKS_ATTACKS);
        if (blocks == null || isHiddenOwn(avatar)) {
            return;
        }
        // Mirrors LivingEntity.getItemBlockingWith: the shield only blocks once it was raised for its block delay.
        float ticks = avatar.ticksUsingItem(arm);
        pending = ticks > 0.0F && ticks >= blocks.blockDelayTicks() ? blockedColor : hitColor;
    }

    /** Called by the held item mixin after the item in hand is drawn. */
    public static void end() {
        pending = 0;
    }

    /** Called by the shield renderer mixin after it submits the shield model; draws the pending outline. */
    public static void submitOutline(PoseStack pose, SubmitNodeCollector collector) {
        if (pending != 0) {
            float width = Minecraft.getInstance().getWindow().getAppropriateLineWidth() * lineScale;
            collector.submitShapeOutline(pose, PLATE, RenderTypes.lines(), pending, width, false);
        }
    }

    private static boolean isHiddenOwn(AvatarRenderState avatar) {
        LocalPlayer player = Minecraft.getInstance().player;
        return !showOwn && player != null && avatar.id == player.getId();
    }
}
