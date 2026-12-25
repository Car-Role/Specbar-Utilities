package com.specbar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

public class SpecBarOverlay extends Overlay
{
    private static final Stroke BORDER_STROKE = new BasicStroke(2);
    private static final int MARKER_WIDTH = 2;
    private static final int MARKER_LENGTH = 5;
    private static final int FULL_ENERGY = 1000;

    private final Client client;
    private final SpecBarPlugin plugin;
    private final SpecBarConfig config;

    // Spec bar bounds relative to the combat interface, remembered while the bar is
    // visible so the "no spec weapon" border lands exactly where the bar would be.
    private Rectangle lastBarOffset;

    @Inject
    private SpecBarOverlay(Client client, SpecBarPlugin plugin, SpecBarConfig config)
    {
        this.client = client;
        this.plugin = plugin;
        this.config = config;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        ColorPalette colors = ColorPalette.of(config);
        boolean anyBarShown = false;
        for (SpecBar bar : SpecBar.values())
        {
            Rectangle bounds = plugin.getBounds(bar);
            if (bounds == null)
            {
                continue;
            }

            anyBarShown = true;
            if (bar == SpecBar.FULL)
            {
                rememberBarOffset(bounds);
            }
            renderBar(graphics, bar, bounds, colors);
            if (bar == SpecBar.FULL && plugin.isGraniteMaulMode())
            {
                renderGraniteMaul(graphics, bounds);
            }
        }

        if (!anyBarShown && config.showBorderWithoutSpecWeapon())
        {
            renderBorderWithoutSpecWeapon(graphics, colors);
        }
        return null;
    }

    // Priority order: Click > Hover > Idle
    private void renderBar(Graphics2D graphics, SpecBar bar, Rectangle bounds, ColorPalette colors)
    {
        GraniteMaulTracker.State maul = bar == SpecBar.FULL && plugin.isGraniteMaulMode()
            ? plugin.getGraniteMaul().getState() : GraniteMaulTracker.State.OFF;
        // With the granite maul, a special attack can be ready while the bar is turned off
        boolean active = bar.isFollowsSpecState() && plugin.isSpecActive() || maul != GraniteMaulTracker.State.OFF;

        if (config.enableClickEffect() && maul == GraniteMaulTracker.State.TWO_READY)
        {
            renderEffect(graphics, bounds, config.graniteMaulDoubleAreaColor(), config.graniteMaulDoubleBorderColor());
        }
        else if (config.enableClickEffect() && active)
        {
            renderEffect(graphics, bounds, colors.getClickArea(), colors.getClickBorder());
        }
        else if (config.enableHoverEffect() && plugin.getHoveredBar() == bar)
        {
            renderEffect(graphics, bounds, colors.getHoverArea(), colors.getHoverBorder());
        }
        else if (config.enableIdleBorder())
        {
            renderEffect(graphics, bounds, colors.getIdleArea(), colors.getIdleBorder());
        }
    }

    private void renderGraniteMaul(Graphics2D graphics, Rectangle bounds)
    {
        if (config.graniteMaulMarkers())
        {
            // The energy fill grows to the width of the empty bar behind it
            Widget emptyBar = client.getWidget(InterfaceID.CombatInterface.SP_EMPTY);
            Rectangle full = emptyBar == null || emptyBar.isHidden() ? bounds : emptyBar.getBounds();
            graphics.setColor(config.graniteMaulMarkerColor());
            for (int x : markerOffsets(plugin.getGraniteMaul().getCost(), full.width))
            {
                // Only at the edges, because the text is in the middle
                graphics.fillRect(full.x + x, full.y, MARKER_WIDTH, MARKER_LENGTH);
                graphics.fillRect(full.x + x, full.y + full.height - MARKER_LENGTH, MARKER_WIDTH, MARKER_LENGTH);
            }
        }

        if (config.graniteMaulLabel())
        {
            String label = label(plugin.getGraniteMaul().getState());
            if (!config.hideSpecBarText())
            {
                label += ": " + client.getVarpValue(VarPlayerID.SA_ENERGY) / 10 + "%";
            }
            graphics.setFont(FontManager.getRunescapeSmallFont());
            FontMetrics metrics = graphics.getFontMetrics();
            OverlayUtil.renderTextLocation(graphics, new Point(
                bounds.x + (bounds.width - metrics.stringWidth(label)) / 2,
                bounds.y + (bounds.height - metrics.getHeight()) / 2 + metrics.getAscent()), label, Color.WHITE);
        }
    }

    /**
     * @return where to draw a marker for each special attack that fits in a full bar
     */
    static List<Integer> markerOffsets(int cost, int width)
    {
        List<Integer> offsets = new ArrayList<>();
        for (int energy = cost; cost > 0 && energy <= FULL_ENERGY; energy += cost)
        {
            offsets.add(Math.min(width * energy / FULL_ENERGY, width - MARKER_WIDTH));
        }
        return offsets;
    }

    private static String label(GraniteMaulTracker.State state)
    {
        switch (state)
        {
            case ONE_READY:
                return "1 spec ready";
            case TWO_READY:
                return "2 specs ready";
            case NO_ENERGY:
                return "Not enough energy";
            default:
                return "Spec off";
        }
    }

    private void rememberBarOffset(Rectangle bounds)
    {
        Widget combatTab = client.getWidget(InterfaceID.CombatInterface.UNIVERSE);
        if (combatTab == null || combatTab.isHidden())
        {
            return;
        }
        Rectangle tab = combatTab.getBounds();
        lastBarOffset = new Rectangle(bounds.x - tab.x, bounds.y - tab.y, bounds.width, bounds.height);
    }

    private void renderBorderWithoutSpecWeapon(Graphics2D graphics, ColorPalette colors)
    {
        Widget combatTab = client.getWidget(InterfaceID.CombatInterface.UNIVERSE);
        Widget barWidget = client.getWidget(SpecBar.FULL.getBarComponent());
        if (combatTab == null || combatTab.isHidden() || barWidget == null)
        {
            return;
        }

        Rectangle bounds = barBoundsWhileHidden(barWidget, combatTab);
        if (bounds != null && !bounds.isEmpty())
        {
            renderEffect(graphics, bounds, colors.getIdleArea(), colors.getIdleBorder());
        }
    }

    private Rectangle barBoundsWhileHidden(Widget barWidget, Widget combatTab)
    {
        Rectangle tab = combatTab.getBounds();
        if (lastBarOffset != null)
        {
            return new Rectangle(tab.x + lastBarOffset.x, tab.y + lastBarOffset.y,
                lastBarOffset.width, lastBarOffset.height);
        }

        // No spec weapon equipped yet this session: resolve the bar's position from its
        // layout offsets up to the first visible ancestor.
        int x = 0;
        int y = 0;
        Widget w = barWidget;
        while (w != null && w.isHidden())
        {
            x += w.getRelativeX();
            y += w.getRelativeY();
            w = w.getParent();
        }
        if (w == null)
        {
            return null;
        }
        Point origin = w.getCanvasLocation();
        if (origin == null)
        {
            return null;
        }
        return new Rectangle(origin.getX() + x, origin.getY() + y, barWidget.getWidth(), barWidget.getHeight());
    }

    private static void renderEffect(Graphics2D graphics, Rectangle bounds, Color areaColor, Color borderColor)
    {
        graphics.setColor(areaColor);
        graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

        graphics.setColor(borderColor);
        graphics.setStroke(BORDER_STROKE);
        graphics.drawRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1);
    }
}
