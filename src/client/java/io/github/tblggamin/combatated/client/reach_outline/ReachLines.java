package io.github.tblggamin.combatated.client.reach_outline;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.tblggamin.combatated.client.ui.Theme;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The outline lines of the hitboxes of other players in the frame being drawn. They are found while the frame is
 * extracted, when the players are in the level render state, and written into the line buffer when it is drawn. Both
 * steps reuse their storage, so a frame allocates nothing once the lists have grown to fit it.
 */
final class ReachLines implements ReachSphere.Parts, SubmitNodeCollector.CustomGeometryRenderer {
    // Numbers per line: the world position of its start and of its end.
    private static final int LINE = 6;

    private final ReachSphere sphere = new ReachSphere();
    private final DoubleArrayList inReachLines = new DoubleArrayList();
    private final DoubleArrayList outOfReachLines = new DoubleArrayList();
    private final Vector3f position = new Vector3f();
    private final Vector3f normal = new Vector3f();
    private final double maxDistanceSq;
    private final boolean showOutOfReach;
    private final int inReachColor;
    private final int outOfReachColor;
    private final float lineScale;

    private double cameraX;
    private double cameraY;
    private double cameraZ;
    private float lineWidth;

    ReachLines(ReachOutline.Options options, Theme theme) {
        double maxDistance = options.maxDistance();
        maxDistanceSq = maxDistance * maxDistance;
        showOutOfReach = options.showOutOfReach();
        inReachColor = theme.good();
        outOfReachColor = theme.bad();
        lineScale = theme.lineWidth();
    }

    /** Finds the lines of the players of the frame; they are gone from the render state once it is submitted. */
    void extract(LevelExtractionContext context) {
        inReachLines.clear();
        outOfReachLines.clear();
        LocalPlayer self = Minecraft.getInstance().player;
        if (self == null || self.isSpectator()) {
            return;
        }
        // Players are never frozen, so this is the partial tick that every player of the frame is drawn at.
        double partialTick = context.deltaTracker().getGameTimeDeltaPartialTick(true);
        sphere.set(
                Mth.lerp(partialTick, self.xOld, self.getX()),
                Mth.lerp(partialTick, self.yOld, self.getY()) + self.getEyeHeight(),
                Mth.lerp(partialTick, self.zOld, self.getZ()),
                self.entityInteractionRange());
        List<EntityRenderState> states = context.levelState().entityRenderStates;
        for (int i = 0, size = states.size(); i < size; i++) {
            if (states.get(i) instanceof AvatarRenderState player && isOutlined(player, self.getId())) {
                outline(player);
            }
        }
    }

    /** Hands the lines to the renderer, which writes them when the frame is drawn. */
    void submit(LevelRenderContext context) {
        if (inReachLines.isEmpty() && outOfReachLines.isEmpty()) {
            return;
        }
        // The camera the entities of this frame were just submitted relative to.
        Vec3 camera = context.levelState().cameraRenderState.pos;
        cameraX = camera.x();
        cameraY = camera.y();
        cameraZ = camera.z();
        lineWidth = Minecraft.getInstance().getWindow().getAppropriateLineWidth() * lineScale;
        context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.lines(), this);
    }

    @Override
    public void part(boolean inReach, double x0, double y0, double z0, double x1, double y1, double z1) {
        if (inReach) {
            add(inReachLines, x0, y0, z0, x1, y1, z1);
        } else if (showOutOfReach) {
            add(outOfReachLines, x0, y0, z0, x1, y1, z1);
        }
    }

    @Override
    public void render(PoseStack.Pose pose, VertexConsumer buffer) {
        // What you can hit goes last, so it wins where a part out of reach ends against it.
        write(outOfReachLines, outOfReachColor, pose, buffer);
        write(inReachLines, inReachColor, pose, buffer);
    }

    private static boolean isOutlined(AvatarRenderState player, int selfId) {
        return EntityTypes.PLAYER.equals(player.entityType)
                && player.id != selfId
                && !player.isSpectator
                && !player.isInvisibleToPlayer
                && player.deathTime <= 0.0F;
    }

    // The hitbox is built the way Entity.makeBoundingBox does, around the position the player is drawn at.
    private void outline(AvatarRenderState player) {
        double half = player.boundingBoxWidth / 2.0;
        double minX = player.x - half;
        double minZ = player.z - half;
        double maxX = player.x + half;
        double maxY = player.y + player.boundingBoxHeight;
        double maxZ = player.z + half;
        if (sphere.distanceSq(minX, player.y, minZ, maxX, maxY, maxZ) <= maxDistanceSq) {
            sphere.split(minX, player.y, minZ, maxX, maxY, maxZ, this);
        }
    }

    private static void add(DoubleArrayList lines, double x0, double y0, double z0, double x1, double y1, double z1) {
        lines.add(x0);
        lines.add(y0);
        lines.add(z0);
        lines.add(x1);
        lines.add(y1);
        lines.add(z1);
    }

    private void write(DoubleArrayList lines, int color, PoseStack.Pose pose, VertexConsumer buffer) {
        double[] values = lines.elements();
        for (int i = 0, end = lines.size(); i < end; i += LINE) {
            double dx = values[i + 3] - values[i];
            double dy = values[i + 4] - values[i + 1];
            double dz = values[i + 5] - values[i + 2];
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            // As ShapeOutlineFeatureRenderer does: both vertices carry the direction of the line as their normal.
            pose.transformNormal((float) (dx / length), (float) (dy / length), (float) (dz / length), normal);
            vertex(pose, buffer, color, values[i], values[i + 1], values[i + 2]);
            vertex(pose, buffer, color, values[i + 3], values[i + 4], values[i + 5]);
        }
    }

    private void vertex(PoseStack.Pose pose, VertexConsumer buffer, int color, double x, double y, double z) {
        pose.pose().transformPosition((float) (x - cameraX), (float) (y - cameraY), (float) (z - cameraZ), position);
        buffer.addVertex(position.x(), position.y(), position.z())
                .setColor(color)
                .setNormal(normal.x(), normal.y(), normal.z())
                .setLineWidth(lineWidth);
    }
}
