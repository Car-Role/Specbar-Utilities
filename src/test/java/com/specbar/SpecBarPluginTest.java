package com.specbar;

import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;
import java.awt.Color;

import static org.junit.Assert.*;

/**
 * Test class for SpecBarPlugin - compatible with IntelliJ RuneLite project
 * These tests verify basic functionality without requiring RuneLite runtime dependencies
 */
public class SpecBarPluginTest
{
    @Test
    public void testPluginCreation()
    {
        // Simple test to verify the plugin can be instantiated
        SpecBarPlugin plugin = new SpecBarPlugin();
        assertNotNull("Plugin should be created successfully", plugin);
    }

    @Test
    public void testConfigDefaults()
    {
        // Test that config interface has proper default values
        SpecBarConfig config = new SpecBarConfig() {};
        
        assertTrue("Hover effect should be enabled by default", config.enableHoverEffect());
        assertTrue("Click effect should be enabled by default", config.enableClickEffect());
        
        // Test hover settings (integrated color+opacity)
        assertEquals(new Color(135, 206, 250, 60), config.hoverAreaColor());
        assertEquals(new Color(30, 144, 255, 180), config.hoverBorderColor());
        
        // Test click settings (integrated color+opacity)
        assertEquals(new Color(255, 165, 0, 100), config.clickAreaColor());
        assertEquals(new Color(255, 69, 0, 220), config.clickBorderColor());
        
        // Test effect settings
        assertTrue(config.enableHoverEffect());
        assertTrue(config.enableClickEffect());
        assertFalse(config.hideSpecBarText()); // Should be disabled by default
        assertFalse(config.enableIdleBorder()); // Should be disabled by default
        
        // Test idle state settings
        assertEquals(new Color(128, 128, 128, 30), config.idleAreaColor());
        assertEquals(new Color(128, 128, 128, 100), config.idleBorderColor());
        
        // Test color preset setting
        assertEquals(SpecBarConfig.ColorPreset.CUSTOM, config.colorPreset());
    }

    @Test
    public void testPluginDescriptor()
    {
        // Verify the plugin has the required RuneLite plugin descriptor
        Class<SpecBarPlugin> pluginClass = SpecBarPlugin.class;
        assertTrue("Plugin should have PluginDescriptor annotation",
                pluginClass.isAnnotationPresent(net.runelite.client.plugins.PluginDescriptor.class));
        
        net.runelite.client.plugins.PluginDescriptor descriptor = 
                pluginClass.getAnnotation(net.runelite.client.plugins.PluginDescriptor.class);
        
        assertEquals("Plugin name should match", "Spec Bar Utilities", descriptor.name());
        assertFalse("Plugin should have a description", descriptor.description().isEmpty());
        assertTrue("Plugin should have tags", descriptor.tags().length > 0);
    }

    @Test
    public void testClickStateFollowsPredictionThenServer()
    {
        long now = 1000;
        // Fresh click prediction wins while the server hasn't confirmed yet
        assertTrue(SpecBarPlugin.resolveClickState(false, true, now + 500, now));
        assertFalse(SpecBarPlugin.resolveClickState(true, false, now + 500, now));
        // Once the prediction expires, the server's spec state is shown
        assertTrue(SpecBarPlugin.resolveClickState(true, false, now, now));
        assertFalse(SpecBarPlugin.resolveClickState(false, true, now - 1, now));
    }

    @Test
    public void testPresetLeavesCustomColorsAlone()
    {
        SpecBarConfig custom = new SpecBarConfig() {};
        assertEquals(custom.hoverAreaColor(), ColorPalette.of(custom).getHoverArea());

        SpecBarConfig preset = new SpecBarConfig()
        {
            @Override
            public ColorPreset colorPreset()
            {
                return ColorPreset.WARM_ORANGE;
            }
        };
        assertEquals(new Color(255, 165, 0, 120), ColorPalette.of(preset).getHoverArea());
        assertEquals(custom.hoverAreaColor(), preset.hoverAreaColor());
    }

    @Test
    public void testEveryPresetHasColors()
    {
        for (SpecBarConfig.ColorPreset preset : SpecBarConfig.ColorPreset.values())
        {
            assertEquals(preset == SpecBarConfig.ColorPreset.CUSTOM, ColorPalette.forPreset(preset) == null);
        }
    }

    @Test
    public void testSpecToggleClicks()
    {
        // The bar itself, whatever its text, and the minimap orb
        assertTrue(SpecBarPlugin.isSpecToggle("Use", "", SpecBar.FULL));
        assertTrue(SpecBarPlugin.isSpecToggle("Use", "", SpecBar.MAINHAND));
        assertTrue(SpecBarPlugin.isSpecToggle("Use", "Special Attack", null));
        // The shield's bar has its own charge
        assertFalse(SpecBarPlugin.isSpecToggle("Use", "Special Attack", SpecBar.OFFHAND));
        // Closing a menu, or using an item
        assertFalse(SpecBarPlugin.isSpecToggle("Cancel", "", null));
        assertFalse(SpecBarPlugin.isSpecToggle("Use", "Knife", null));
    }

    @Test
    public void testComponentsBelongToOneBar()
    {
        assertEquals(SpecBar.FULL, SpecBar.ofComponent(InterfaceID.CombatInterface.SPECIAL_ATTACK));
        assertEquals(SpecBar.MAINHAND, SpecBar.ofComponent(InterfaceID.CombatInterface.SP_ICON_MAINHAND));
        assertEquals(SpecBar.OFFHAND, SpecBar.ofComponent(InterfaceID.CombatInterface.CURRENTENERGY_COLOUR_OFFHAND));
        assertNull(SpecBar.ofComponent(InterfaceID.CombatInterface.RETALIATE));
        assertNull(SpecBar.ofComponent(0));
    }
}
