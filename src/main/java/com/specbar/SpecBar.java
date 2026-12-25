package com.specbar;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.InterfaceID;

/**
 * The special attack bars of the Combat Options tab. The game shows FULL for a single
 * special attack, and MAINHAND next to OFFHAND when a shield brings its own special
 * attack (such as the Rondache, added in October 2026).
 */
@Getter
@RequiredArgsConstructor
enum SpecBar
{
    FULL(InterfaceID.CombatInterface.CURRENTENERGY_COLOUR, InterfaceID.CombatInterface.SP_INDICATOR, true),
    MAINHAND(InterfaceID.CombatInterface.CURRENTENERGY_COLOUR_MAINHAND, InterfaceID.CombatInterface.SP_INDICATOR_MAINHAND, true),
    // The shield runs on its own charge, not on the spec state in SA_ATTACK
    OFFHAND(InterfaceID.CombatInterface.CURRENTENERGY_COLOUR_OFFHAND, InterfaceID.CombatInterface.SP_INDICATOR_OFFHAND, false);

    private final int barComponent;
    private final int textComponent;
    private final boolean followsSpecState;
}
