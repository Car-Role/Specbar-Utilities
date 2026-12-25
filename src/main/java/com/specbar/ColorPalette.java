package com.specbar;

import java.awt.Color;
import lombok.Value;

/**
 * The six colors used to draw the bar: an area and a border for each state.
 */
@Value
class ColorPalette
{
    Color hoverArea;
    Color hoverBorder;
    Color clickArea;
    Color clickBorder;
    Color idleArea;
    Color idleBorder;

    /**
     * The colors to draw with. A preset supplies its own colors and never touches the
     * user's color pickers, so switching back to Custom always brings them back.
     */
    static ColorPalette of(SpecBarConfig config)
    {
        ColorPalette preset = forPreset(config.colorPreset());
        return preset != null ? preset : custom(config);
    }

    static ColorPalette custom(SpecBarConfig config)
    {
        return new ColorPalette(
            config.hoverAreaColor(), config.hoverBorderColor(),
            config.clickAreaColor(), config.clickBorderColor(),
            config.idleAreaColor(), config.idleBorderColor());
    }

    /**
     * @return the preset's colors, or null for CUSTOM
     */
    static ColorPalette forPreset(SpecBarConfig.ColorPreset preset)
    {
        if (preset == null)
        {
            return null;
        }

        switch (preset)
        {
            case CLASSIC_BLUE:
                return new ColorPalette(
                    new Color(100, 149, 237, 120), new Color(65, 105, 225, 220),
                    new Color(0, 100, 200, 160), new Color(0, 50, 150, 255),
                    new Color(173, 216, 230, 25), new Color(135, 206, 250, 80));
            case WARM_ORANGE:
                return new ColorPalette(
                    new Color(255, 165, 0, 120), new Color(255, 140, 0, 220),
                    new Color(220, 20, 60, 160), new Color(180, 0, 0, 255),
                    new Color(255, 218, 185, 25), new Color(255, 160, 122, 80));
            case NATURE_GREEN:
                return new ColorPalette(
                    new Color(144, 238, 144, 120), new Color(34, 139, 34, 220),
                    new Color(0, 128, 0, 160), new Color(0, 100, 0, 255),
                    new Color(240, 255, 240, 25), new Color(152, 251, 152, 80));
            case ROYAL_PURPLE:
                return new ColorPalette(
                    new Color(147, 112, 219, 120), new Color(138, 43, 226, 220),
                    new Color(128, 0, 128, 160), new Color(75, 0, 130, 255),
                    new Color(221, 160, 221, 25), new Color(186, 85, 211, 80));
            case DARK_THEME:
                return new ColorPalette(
                    new Color(96, 96, 96, 120), new Color(160, 160, 160, 220),
                    new Color(32, 32, 32, 160), new Color(220, 220, 220, 255),
                    new Color(48, 48, 48, 25), new Color(80, 80, 80, 80));
            default:
                return null;
        }
    }
}
