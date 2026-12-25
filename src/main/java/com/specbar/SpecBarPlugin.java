package com.specbar;

import com.google.common.collect.ImmutableSet;
import com.google.inject.Provides;
import java.awt.Rectangle;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Point;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.PostClientTick;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
    name = "Spec Bar Utilities",
    description = "Enhances the special attack bar with visual feedback for hover and click states",
    tags = {"combat", "ui", "special attack"}
)
public class SpecBarPlugin extends Plugin
{
    private static final String CONFIG_GROUP = "specbar";
    private static final String PRESET_MIGRATED_KEY = "presetMigrated";

    private static final long HOVER_SUPPRESS_DURATION_MS = 300; // Suppress hover for 300ms after click clear
    private static final long PREDICTION_WINDOW_MS = 1200; // ~2 game ticks

    private static final Set<Integer> GRANITE_MAULS = ImmutableSet.of(
        ItemID.GRANITE_MAUL, ItemID.GRANITE_MAUL_PRETTY, ItemID.GRANITE_MAUL_PLUS,
        ItemID.GRANITE_MAUL_PRETTY_PLUS, ItemID.BR_GRANITE_MAUL);
    // The game's own table of special attack costs by weapon, where 1000 is full energy
    private static final int SPEC_COST_ENUM = 906;

    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private SpecBarConfig config;

    @Inject
    private ConfigManager configManager;

    @Inject
    private OverlayManager overlayManager;

    @Inject
    private SpecBarOverlay specBarOverlay;

    @Inject
    private GraniteMaulPanel graniteMaulPanel;

    @Getter
    private final GraniteMaulTracker graniteMaul = new GraniteMaulTracker();

    // The bar to show the hover effect on, or null
    @Getter
    private SpecBar hoveredBar;
    private long lastClickClearTime = 0;

    // Spec armed state comes from the game (varp SA_ATTACK). A click shows the
    // expected state immediately until the server confirms it or the window expires.
    private boolean specArmed = false;
    private boolean predictedArmed = false;
    private long predictionExpiresAt = 0;

    // The text removed from each bar, so it can be put back
    private final Map<SpecBar, String> hiddenText = new EnumMap<>(SpecBar.class);

    @Override
    protected void startUp()
    {
        migratePreset();
        overlayManager.add(specBarOverlay);
        overlayManager.add(graniteMaulPanel);
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(specBarOverlay);
        overlayManager.remove(graniteMaulPanel);
        clientThread.invoke(() ->
        {
            for (SpecBar bar : SpecBar.values())
            {
                restoreText(bar);
            }
            graniteMaul.reset();
            hoveredBar = null;
            specArmed = false;
            predictionExpiresAt = 0;
        });
    }

    @Subscribe
    public void onClientTick(ClientTick event)
    {
        boolean wasShowingClick = isSpecActive();
        boolean armed = client.getVarpValue(VarPlayerID.SA_ATTACK) == 1;
        if (armed != specArmed)
        {
            specArmed = armed;
            predictionExpiresAt = 0; // server state changed, it wins over the prediction
        }

        long now = System.currentTimeMillis();
        if (wasShowingClick && !isSpecActive())
        {
            lastClickClearTime = now;
        }

        hoveredBar = now - lastClickClearTime < HOVER_SUPPRESS_DURATION_MS ? null : findBarUnderMouse();
    }

    /**
     * After the game's own scripts have run, so text they just wrote is hidden before it is drawn
     */
    @Subscribe
    public void onPostClientTick(PostClientTick event)
    {
        for (SpecBar bar : SpecBar.values())
        {
            if (config.hideSpecBarText()
                || bar == SpecBar.FULL && isGraniteMaulMode() && config.graniteMaulLabel())
            {
                hideText(bar);
            }
            else
            {
                restoreText(bar);
            }
        }
    }

    /**
     * After the tick's variables and equipment have been updated
     */
    @Subscribe
    public void onGameTick(GameTick event)
    {
        ItemContainer worn = client.getItemContainer(InventoryID.WORN);
        Item weapon = worn == null ? null : worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
        int weaponId = weapon == null ? -1 : weapon.getId();
        int cost = GRANITE_MAULS.contains(weaponId) ? client.getEnum(SPEC_COST_ENUM).getIntValue(weaponId) : 0;
        graniteMaul.onTick(weaponId, cost,
            client.getVarpValue(VarPlayerID.SA_ATTACK) == 1,
            client.getVarpValue(VarPlayerID.SA_ENERGY),
            System.currentTimeMillis());
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
        {
            graniteMaul.reset();
        }
    }

    boolean isGraniteMaulMode()
    {
        return config.graniteMaulMode() && graniteMaul.isMaulEquipped();
    }

    private SpecBar findBarUnderMouse()
    {
        Point mouse = client.getMouseCanvasPosition();
        for (SpecBar bar : SpecBar.values())
        {
            // Any part of the bar counts, because the part that is drawn on may be smaller
            // than the part that can be clicked
            if (getBounds(bar) != null
                && (contains(bar.getBarComponent(), mouse)
                || bar.getOtherComponents().stream().anyMatch(component -> contains(component, mouse))))
            {
                return bar;
            }
        }
        return null;
    }

    private boolean contains(int component, Point mouse)
    {
        Widget widget = client.getWidget(component);
        return widget != null && !widget.isHidden() && widget.contains(mouse);
    }

    /**
     * @return the bar's bounds on the canvas, or null while it is not shown
     */
    Rectangle getBounds(SpecBar bar)
    {
        Widget widget = client.getWidget(bar.getBarComponent());
        return widget == null || widget.isHidden() ? null : widget.getBounds();
    }

    private void hideText(SpecBar bar)
    {
        Widget widget = client.getWidget(bar.getTextComponent());
        if (widget == null)
        {
            return;
        }

        // The game writes the text again whenever the energy changes
        String text = widget.getText();
        if (text != null && !text.isEmpty())
        {
            hiddenText.put(bar, text);
            widget.setText("");
        }
    }

    private void restoreText(SpecBar bar)
    {
        String text = hiddenText.remove(bar);
        if (text == null)
        {
            return;
        }

        Widget widget = client.getWidget(bar.getTextComponent());
        if (widget != null && (widget.getText() == null || widget.getText().isEmpty()))
        {
            widget.setText(text);
        }
    }

    @Subscribe
    public void onMenuOptionClicked(MenuOptionClicked event)
    {
        if (isSpecToggle(event.getMenuOption(), Text.removeTags(event.getMenuTarget()), SpecBar.ofComponent(event.getParam1())))
        {
            predictToggle();
            graniteMaul.onClick(System.currentTimeMillis());
        }
    }

    /**
     * Whether a menu click switches the player's special attack on or off. Goes by what was
     * clicked and not by where the mouse is, because a menu can lie on top of the bar.
     *
     * @param bar the bar that was clicked, or null. The minimap orb is matched by name.
     */
    static boolean isSpecToggle(String option, String target, SpecBar bar)
    {
        if (bar != null)
        {
            return bar.isFollowsSpecState();
        }
        return ("Use".equals(option) || "Activate".equals(option)) && "Special Attack".equals(target);
    }

    @Subscribe
    public void onChatMessage(ChatMessage event)
    {
        if (event.getType() == ChatMessageType.GAMEMESSAGE
            && "You don't have enough power left.".equals(event.getMessage()))
        {
            // Failed special attack attempt - drop the prediction and show the real state
            predictionExpiresAt = 0;
        }
    }

    @Subscribe
    public void onProfileChanged(ProfileChanged event)
    {
        migratePreset();
    }

    /**
     * Presets used to be copied into the color pickers, where they could be edited. Someone
     * who did that sees their edited colors today, so keep them by moving to Custom.
     */
    private void migratePreset()
    {
        if (configManager.getConfiguration(CONFIG_GROUP, PRESET_MIGRATED_KEY) != null)
        {
            return;
        }

        ColorPalette preset = ColorPalette.forPreset(config.colorPreset());
        if (preset != null && !preset.equals(ColorPalette.custom(config)))
        {
            configManager.setConfiguration(CONFIG_GROUP, "colorPreset", SpecBarConfig.ColorPreset.CUSTOM);
        }
        configManager.setConfiguration(CONFIG_GROUP, PRESET_MIGRATED_KEY, true);
    }

    private void predictToggle()
    {
        long now = System.currentTimeMillis();
        boolean next = !resolveClickState(specArmed, predictedArmed, predictionExpiresAt, now);
        if (!next)
        {
            lastClickClearTime = now; // Hover effect will be suppressed for HOVER_SUPPRESS_DURATION_MS
        }
        predictedArmed = next;
        predictionExpiresAt = now + PREDICTION_WINDOW_MS;
    }

    boolean isSpecActive()
    {
        return resolveClickState(specArmed, predictedArmed, predictionExpiresAt, System.currentTimeMillis());
    }

    static boolean resolveClickState(boolean serverArmed, boolean predicted, long predictionExpiresAt, long now)
    {
        return now < predictionExpiresAt ? predicted : serverArmed;
    }

    @Provides
    SpecBarConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(SpecBarConfig.class);
    }
}
