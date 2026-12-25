[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/car_role)

https://github.com/user-attachments/assets/ce4eda2a-d9e0-4904-ab9a-bddcd7dfadff

# Spec Bar Utilities

Enhances the Specbar to accurately display the clickbox, instantly show if your mouse is hovering over the specbar, and show if you clicked the specbar. 

Normally you have to wait until the next tick to know if you clicked the specbar, this plugin fixes that

If you equip a shield with its own special attack, such as the Rondache, the game shows two bars. Both get the hover effect and the idle border. The click effect follows your weapon's special attack.

## Configuration

### Color Presets
- **Color Preset**: Pick a ready-made theme, or Custom to use your own colors. A preset never changes your own colors.

### Visual Effects
- **Enable Hover Effect**: Highlight the bar while your mouse is over it (default: on)
- **Enable Click Effect**: Highlight the bar as soon as you click it, and while your special attack is on (default: on)
- **Enable Idle Border**: Keep a border around the bar the rest of the time (default: off)
- **Hide Spec Bar Text**: Remove the text from the bar (default: off)
- **Border Without Spec Weapon**: Draw the idle border where the bar would be when you have no special attack (default: off)

### Hover, Click and Idle Colors
- An area color and a border color for each state, used when Color Preset is Custom. Opacity is part of each color.

### Granite Maul
Shown only while a granite maul is equipped, to make its special attack easier to understand.
- **State On Bar**: Replaces the bar's text with what is ready: off, one spec, or two specs (default: on)
- **Energy Markers**: Marks the energy for each spec: 60%, or 50% and 100% with the ornate handle (default: on)
- **Last Clicks Panel**: Says which game ticks your last clicks landed on, and how many specs fired, such as "3 clicks in 1 tick, 2 specs fired" (default: on). If a triple click was split across two ticks, it says how. Hold Alt to move it.
- **Double Area, Double Border and Marker Color**: The bar takes the double colors while two specs are ready, if Enable Click Effect is on

How the special attack works, according to the [OSRS Wiki](https://oldschool.runescape.wiki/w/Granite_maul):
- For 5 ticks after you attack a target, one click on the bar next to them fires a spec without clicking them again.
- Two clicks in the same tick do not fire by themselves. Turning the bar on and off again gets two specs ready for 3 ticks. Clicking your target fires as many as you have energy for, and so does a third click on the bar if you attacked them in the last 5 ticks.
- A triple click that crosses into the next tick counts as a single and a double click. If the single comes first, it can fire one spec alone, and the double only gets the next ones ready.

The panel works out which tick a click landed on from the bar's state and your connection's delay, so it can be off by one when you click right as a tick ends.

## License

This project is licensed under the BSD 2-Clause License.
