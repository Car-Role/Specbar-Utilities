package com.specbar;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * Says what the last granite maul clicks did. A separate panel, so that it can also be read
 * when the special attack orb is used and the Combat Options tab is closed.
 */
class GraniteMaulPanel extends OverlayPanel
{
    private static final int WIDTH = 170;

    private final SpecBarPlugin plugin;
    private final SpecBarConfig config;

    @Inject
    private GraniteMaulPanel(SpecBarPlugin plugin, SpecBarConfig config)
    {
        super(plugin);
        this.plugin = plugin;
        this.config = config;
        setPosition(OverlayPosition.TOP_LEFT);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        GraniteMaulTracker maul = plugin.getGraniteMaul();
        if (!config.graniteMaulMode() || !config.graniteMaulResult() || !maul.hasResult())
        {
            return null;
        }

        panelComponent.setPreferredSize(new Dimension(WIDTH, 0));
        panelComponent.getChildren().add(TitleComponent.builder().text("Granite maul").build());
        String clicks = maul.describeClicks();
        if (!clicks.isEmpty())
        {
            panelComponent.getChildren().add(LineComponent.builder().left(clicks).build());
        }
        panelComponent.getChildren().add(LineComponent.builder().left(maul.describeOutcome()).build());
        String reason = maul.describeReason();
        if (!reason.isEmpty())
        {
            panelComponent.getChildren().add(LineComponent.builder().left(reason).leftColor(Color.LIGHT_GRAY).build());
        }
        return super.render(graphics);
    }
}
