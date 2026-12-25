package com.specbar;

import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

import java.awt.Color;

@ConfigGroup("specbar")
public interface SpecBarConfig extends Config
{
    @ConfigSection(
        name = "Color Presets",
        description = "Pre-configured color themes for all states",
        position = 0
    )
    String colorPresetsSection = "colorPresets";

    @ConfigSection(
        name = "Visual Effects",
        description = "Configure the visual feedback effects",
        position = 1
    )
    String visualEffectsSection = "visualEffects";

    @ConfigSection(
        name = "Hover Colors",
        description = "Colors for the hover state, used when Color Preset is Custom",
        position = 2
    )
    String hoverColorsSection = "hoverColors";

    @ConfigSection(
        name = "Click Colors",
        description = "Colors for the click state, used when Color Preset is Custom",
        position = 3
    )
    String clickColorsSection = "clickColors";

    @ConfigSection(
        name = "Idle Colors",
        description = "Colors for the idle border, used when Color Preset is Custom",
        position = 4
    )
    String idleStateSection = "idleState";

    @ConfigSection(
        name = "Granite Maul",
        description = "Show how the granite maul's special attack responds to your clicks. Only active while one is equipped",
        position = 5
    )
    String graniteMaulSection = "graniteMaul";

    @ConfigItem(
        keyName = "colorPreset",
        name = "Color Preset",
        description = "A color theme for all states. Custom uses the colors you pick in the sections below",
        section = colorPresetsSection,
        position = 0
    )
    default ColorPreset colorPreset()
    {
        return ColorPreset.CUSTOM;
    }

    @ConfigItem(
        keyName = "enableHoverEffect",
        name = "Enable Hover Effect",
        description = "Show visual feedback when hovering over the special attack bar",
        section = visualEffectsSection,
        position = 0
    )
    default boolean enableHoverEffect()
    {
        return true;
    }

    @ConfigItem(
        keyName = "enableClickEffect",
        name = "Enable Click Effect",
        description = "Show visual feedback when clicking the special attack bar",
        section = visualEffectsSection,
        position = 1
    )
    default boolean enableClickEffect()
    {
        return true;
    }

    @ConfigItem(
        keyName = "enableIdleBorder",
        name = "Enable Idle Border",
        description = "Show a persistent border around the special attack bar when not interacting",
        section = visualEffectsSection,
        position = 2
    )
    default boolean enableIdleBorder()
    {
        return false;
    }

    @ConfigItem(
        keyName = "hideSpecBarText",
        name = "Hide Spec Bar Text",
        description = "Hide the percentage text on the special attack bar for a cleaner look",
        section = visualEffectsSection,
        position = 3
    )
    default boolean hideSpecBarText()
    {
        return false;
    }

    @ConfigItem(
        keyName = "showBorderWithoutSpecWeapon",
        name = "Border Without Spec Weapon",
        description = "In the Combat Options tab, draw the idle border where the special attack bar sits even when the equipped weapon has no special attack",
        section = visualEffectsSection,
        position = 4
    )
    default boolean showBorderWithoutSpecWeapon()
    {
        return false;
    }

    // Hover State Settings
    @Alpha
    @ConfigItem(
        keyName = "hoverAreaColor",
        name = "Hover Area Color",
        description = "Color and opacity for the hover area fill of the special attack bar",
        section = hoverColorsSection,
        position = 0
    )
    default Color hoverAreaColor()
    {
        return new Color(135, 206, 250, 60); // Light sky blue with transparency
    }

    @Alpha
    @ConfigItem(
        keyName = "hoverBorderColor",
        name = "Hover Border Color",
        description = "Color and opacity for the border when hovering over the special attack bar",
        section = hoverColorsSection,
        position = 1
    )
    default Color hoverBorderColor()
    {
        return new Color(30, 144, 255, 180); // Dodger blue with higher opacity
    }

    // Click State Settings
    @Alpha
    @ConfigItem(
        keyName = "clickAreaColor",
        name = "Click Area Color",
        description = "Color and opacity for the area fill when clicking the special attack bar",
        section = clickColorsSection,
        position = 0
    )
    default Color clickAreaColor()
    {
        return new Color(255, 165, 0, 100); // Orange with transparency for high contrast
    }

    @Alpha
    @ConfigItem(
        keyName = "clickBorderColor",
        name = "Click Border Color",
        description = "Color and opacity for the border when clicking the special attack bar",
        section = clickColorsSection,
        position = 1
    )
    default Color clickBorderColor()
    {
        return new Color(255, 69, 0, 220); // Red-orange with high opacity for visibility
    }

    // Idle State Settings
    @Alpha
    @ConfigItem(
        keyName = "idleAreaColor",
        name = "Idle Area Color",
        description = "Color and opacity for the idle area fill of the special attack bar",
        section = idleStateSection,
        position = 0
    )
    default Color idleAreaColor()
    {
        return new Color(128, 128, 128, 30); // Very subtle gray fill
    }

    @Alpha
    @ConfigItem(
        keyName = "idleBorderColor",
        name = "Idle Border Color",
        description = "Color and opacity for the idle border around the special attack bar",
        section = idleStateSection,
        position = 1
    )
    default Color idleBorderColor()
    {
        return new Color(128, 128, 128, 100); // Light gray with low opacity for subtle indication
    }

    // Granite Maul Settings
    @ConfigItem(
        keyName = "graniteMaulMode",
        name = "Granite Maul Mode",
        description = "Turns on everything in this section while a granite maul is equipped",
        section = graniteMaulSection,
        position = 0
    )
    default boolean graniteMaulMode()
    {
        return true;
    }

    @ConfigItem(
        keyName = "graniteMaulLabel",
        name = "State On Bar",
        description = "Write on the bar whether it is off, or has one or two special attacks ready",
        section = graniteMaulSection,
        position = 1
    )
    default boolean graniteMaulLabel()
    {
        return true;
    }

    @ConfigItem(
        keyName = "graniteMaulMarkers",
        name = "Energy Markers",
        description = "Mark the energy needed for each special attack: 60%, or 50% and 100% with the ornate handle",
        section = graniteMaulSection,
        position = 2
    )
    default boolean graniteMaulMarkers()
    {
        return true;
    }

    @ConfigItem(
        keyName = "graniteMaulResult",
        name = "Last Clicks Panel",
        description = "Show which game ticks your last clicks landed on, and how many special attacks fired",
        section = graniteMaulSection,
        position = 3
    )
    default boolean graniteMaulResult()
    {
        return true;
    }

    @Alpha
    @ConfigItem(
        keyName = "graniteMaulDoubleAreaColor",
        name = "Double Area Color",
        description = "Color and opacity for the area fill while two special attacks are ready",
        section = graniteMaulSection,
        position = 4
    )
    default Color graniteMaulDoubleAreaColor()
    {
        return new Color(200, 0, 255, 100);
    }

    @Alpha
    @ConfigItem(
        keyName = "graniteMaulDoubleBorderColor",
        name = "Double Border Color",
        description = "Color and opacity for the border while two special attacks are ready",
        section = graniteMaulSection,
        position = 5
    )
    default Color graniteMaulDoubleBorderColor()
    {
        return new Color(230, 120, 255, 255);
    }

    @Alpha
    @ConfigItem(
        keyName = "graniteMaulMarkerColor",
        name = "Marker Color",
        description = "Color and opacity for the energy markers",
        section = graniteMaulSection,
        position = 6
    )
    default Color graniteMaulMarkerColor()
    {
        return new Color(255, 255, 255, 200);
    }

    enum ColorPreset
    {
        CUSTOM("Custom"),
        CLASSIC_BLUE("Classic Blue"),
        WARM_ORANGE("Warm Orange"),
        NATURE_GREEN("Nature Green"),
        ROYAL_PURPLE("Royal Purple"),
        DARK_THEME("Dark Theme");

        private final String displayName;

        ColorPreset(String displayName)
        {
            this.displayName = displayName;
        }

        @Override
        public String toString()
        {
            return displayName;
        }
    }
}
