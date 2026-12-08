package io.github.tblggamin.combatated.client.stats_hud;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.tblggamin.combatated.client.ui.CachedText;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import io.github.tblggamin.combatated.client.ui.Theme;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.util.Util;

/** The stats lines, in the order FPS, ping, CPS, kills and deaths. */
final class StatsHudElement implements HudElement {
    private static final int MARGIN = 2;
    private static final int LINE_PITCH = 10;
    private static final int TICKS_PER_SECOND = 20;
    private static final int MAX_PING_MS = 9999;
    private static final int UNKNOWN_PING = -1;

    private final StatsHud.Options options;
    private final HudPainter painter;
    private final Theme theme;
    private final ClickCounter attackClicks = new ClickCounter();
    private final ClickCounter useClicks = new ClickCounter();
    private final CachedText fpsText = new CachedText();
    private final CachedText pingText = new CachedText();
    private final CachedText cpsText = new CachedText();
    private final KillCounter killCounter = new KillCounter();
    private final CachedText kdText = new CachedText();

    private int fps;
    private int attackCps;
    private int useCps;
    private int ticksUntilPing;
    // Written by the pong handler, which is not the client thread.
    private volatile int pingMs = UNKNOWN_PING;

    StatsHudElement(StatsHud.Options options, HudPainter painter) {
        this.options = options;
        this.painter = painter;
        this.theme = painter.theme();
    }

    void onKeyClick(InputConstants.Key key) {
        if (!options.showCps()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.keyAttack.matches(key)) {
            attackClicks.record(Util.getMillis());
        } else if (mc.options.keyUse.matches(key)) {
            useClicks.record(Util.getMillis());
        }
    }

    void onPong(long sentAtMillis) {
        pingMs = Math.clamp(Util.getMillis() - sentAtMillis, 0, MAX_PING_MS);
    }

    void resetKd() {
        killCounter.reset();
    }

    void onGameMessage(Component message, boolean overlay) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!overlay && player != null && DeathMessage.isKillBy(message, player.getUUID())) {
            killCounter.kill();
        }
    }

    void onPlayerKilled(int playerId) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (options.showKd() && player != null && player.getId() == playerId) {
            killCounter.death();
        }
    }

    void tick(Minecraft mc) {
        fps = mc.getFps();
        long now = Util.getMillis();
        attackCps = attackClicks.count(now);
        useCps = useClicks.count(now);

        ClientPacketListener connection = mc.getConnection();
        if (connection == null || mc.isLocalServer() || !options.showPing()) {
            pingMs = UNKNOWN_PING;
            ticksUntilPing = 0;
        } else if (ticksUntilPing-- <= 0) {
            ticksUntilPing = options.pingIntervalSeconds() * TICKS_PER_SECOND;
            connection.send(new ServerboundPingRequestPacket(now));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) {
            return;
        }
        int ping = pingMs;
        boolean showPing = options.showPing() && ping >= 0;
        int visible = (options.showFps() ? 1 : 0)
                + (showPing ? 1 : 0)
                + (options.showCps() ? 1 : 0)
                + (options.showKd() ? 1 : 0);
        int y = options.corner().bottom() ? g.guiHeight() - MARGIN - visible * LINE_PITCH : MARGIN;

        if (options.showFps()) {
            draw(g, fpsText.get(fps, StatsHudElement::formatFps), theme.text(), y);
            y += LINE_PITCH;
        }
        if (showPing) {
            draw(g, pingText.get(ping, StatsHudElement::formatPing), pingColor(ping), y);
            y += LINE_PITCH;
        }
        if (options.showCps()) {
            draw(g, cpsText.get(attackCps * 1000 + useCps, StatsHudElement::formatCps), theme.text(), y);
            y += LINE_PITCH;
        }
        if (options.showKd()) {
            draw(g, kdText.get(killCounter.key(), KillCounter::format), theme.text(), y);
        }
    }

    private int pingColor(int ping) {
        if (ping >= options.pingBadMs()) {
            return theme.bad();
        }
        return ping >= options.pingWarnMs() ? theme.warning() : theme.good();
    }

    private void draw(GuiGraphicsExtractor g, String text, int color, int y) {
        if (options.corner().right()) {
            painter.rightAligned(g, text, g.guiWidth() - MARGIN, y, color);
        } else {
            painter.text(g, text, MARGIN, y, color);
        }
    }

    private static String formatFps(int fps) {
        return fps + " FPS";
    }

    private static String formatPing(int ping) {
        return ping + " ms";
    }

    private static String formatCps(int key) {
        return key / 1000 + " | " + key % 1000 + " CPS";
    }
}
