package com.specbar;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import net.runelite.api.gameval.InterfaceID;

/**
 * The special attack bars of the Combat Options tab. The game shows FULL for a single
 * special attack, and MAINHAND next to OFFHAND when a shield brings its own special
 * attack (such as the Rondache, added in October 2026).
 */
@Getter
enum SpecBar
{
    FULL(InterfaceID.CombatInterface.CURRENTENERGY_COLOUR, InterfaceID.CombatInterface.SP_INDICATOR, true,
        InterfaceID.CombatInterface.SP_ATTACKBAR, InterfaceID.CombatInterface.SPECIAL_ATTACK,
        InterfaceID.CombatInterface.SP_EMPTY, InterfaceID.CombatInterface.CURRENTENERGY,
        InterfaceID.CombatInterface.SP_BORDER),
    MAINHAND(InterfaceID.CombatInterface.CURRENTENERGY_COLOUR_MAINHAND, InterfaceID.CombatInterface.SP_INDICATOR_MAINHAND, true,
        InterfaceID.CombatInterface.SP_ATTACKBAR_MAINHAND, InterfaceID.CombatInterface.SPECIAL_ATTACK_MAINHAND,
        InterfaceID.CombatInterface.SPECIAL_ATTACK_BG_MAINHAND, InterfaceID.CombatInterface.SP_EMPTY_MAINHAND,
        InterfaceID.CombatInterface.CURRENTENERGY_MAINHAND, InterfaceID.CombatInterface.SP_BORDER_MAINHAND,
        InterfaceID.CombatInterface.SP_ORB_BORDER_MAINHAND, InterfaceID.CombatInterface.SP_ORB_MAINHAND,
        InterfaceID.CombatInterface.SP_ICON_MAINHAND),
    // The shield runs on its own charge, not on the spec state in SA_ATTACK
    OFFHAND(InterfaceID.CombatInterface.CURRENTENERGY_COLOUR_OFFHAND, InterfaceID.CombatInterface.SP_INDICATOR_OFFHAND, false,
        InterfaceID.CombatInterface.SP_ATTACKBAR_OFFHAND, InterfaceID.CombatInterface.SPECIAL_ATTACK_OFFHAND,
        InterfaceID.CombatInterface.SPECIAL_ATTACK_BG_OFFHAND, InterfaceID.CombatInterface.SP_EMPTY_OFFHAND,
        InterfaceID.CombatInterface.CURRENTENERGY_OFFHAND, InterfaceID.CombatInterface.SP_BORDER_OFFHAND,
        InterfaceID.CombatInterface.SP_ORB_BORDER_OFFHAND, InterfaceID.CombatInterface.SP_ORB_OFFHAND,
        InterfaceID.CombatInterface.SP_ICON_OFFHAND);

    private final int barComponent;
    private final int textComponent;
    private final boolean followsSpecState;
    // The other parts of the bar, any of which may be the one that takes the click
    private final List<Integer> otherComponents;

    SpecBar(int barComponent, int textComponent, boolean followsSpecState, Integer... otherComponents)
    {
        this.barComponent = barComponent;
        this.textComponent = textComponent;
        this.followsSpecState = followsSpecState;
        this.otherComponents = Arrays.asList(otherComponents);
    }

    /**
     * @return the bar that a component is a part of, or null
     */
    static SpecBar ofComponent(int component)
    {
        for (SpecBar bar : values())
        {
            if (component == bar.barComponent || component == bar.textComponent || bar.otherComponents.contains(component))
            {
                return bar;
            }
        }
        return null;
    }
}
