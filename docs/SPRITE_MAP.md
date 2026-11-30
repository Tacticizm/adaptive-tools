# Adaptive Tools GUI sprite map

CONCEPT — NOT FINAL (Britt reviews before merge).

Every file is 256x256 RGBA; blit with textureWidth = textureHeight = 256. `_dark.png` and `_light.png` share **identical** coordinates (alpha masks verified equal), so code only swaps the texture.
Slot positions are the top-left of the 16x16 item area (vanilla convention; the 18x18 frame is at x-1, y-1). Text rects are where code draws labels (8 px tall, default font). No text is baked in.
Fills: horizontal fills crop from the right (draw the left N px); vertical fills crop from the top (draw the bottom N px at y + (h - N)).

## container/base_generator

`assets/adaptivetools/textures/gui/container/base_generator_dark.png` / `assets/adaptivetools/textures/gui/container/base_generator_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 176 | 166 |  |
| flame_burn | 176 | 0 | 14 | 14 | lit flame; draw bottom N rows at flame_area |
| energy_fill_v | 192 | 0 | 16 | 52 | fill for energy_gauge_interior |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 160 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| flame_area | 56 | 36 | 14 | 14 | blit flame_burn here, crop from top (vanilla furnace) |
| status_screen | 76 | 16 | 70 | 54 |  |
| energy_gauge_frame | 150 | 16 | 18 | 54 |  |
| energy_gauge_interior | 151 | 17 | 16 | 52 | blit energy_fill_v here, crop from top (fill grows upward) |
| player_inventory | 7 | 83 | 162 | 54 |  |
| hotbar | 7 | 141 | 162 | 18 |  |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 148 | 8 | code-drawn screen title |
| inventory_label | 8 | 72 | 80 | 8 |  |
| status_line_0 | 79 | 19 | 64 | 8 |  |
| status_line_1 | 79 | 29 | 64 | 8 |  |
| status_line_2 | 79 | 39 | 64 | 8 |  |
| status_line_3 | 79 | 49 | 64 | 8 |  |
| status_line_4 | 79 | 59 | 64 | 8 |  |

### Slots (item top-left)

- fuel: (56, 53)
- player inventory: x = 8 + 18*col, y = 84 + 18*row (rows 0-2); hotbar y = 142 (all listed in sprite_map.json)

## container/wireless_energy_transmitter

`assets/adaptivetools/textures/gui/container/wireless_energy_transmitter_dark.png` / `assets/adaptivetools/textures/gui/container/wireless_energy_transmitter_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 176 | 166 |  |
| energy_fill_h | 0 | 168 | 160 | 12 |  |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 160 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| energy_bar_frame | 7 | 16 | 162 | 14 |  |
| energy_bar_interior | 8 | 17 | 160 | 12 | blit energy_fill_h here, crop from right (fill grows left->right) |
| status_area | 7 | 32 | 162 | 38 |  |
| player_inventory | 7 | 83 | 162 | 54 |  |
| hotbar | 7 | 141 | 162 | 18 |  |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 148 | 8 | code-drawn screen title |
| inventory_label | 8 | 72 | 80 | 8 |  |
| status_line_0 | 10 | 34 | 156 | 8 |  |
| status_line_1 | 10 | 43 | 156 | 8 |  |
| status_line_2 | 10 | 52 | 156 | 8 |  |
| status_line_3 | 10 | 61 | 156 | 8 |  |

### Slots (item top-left)

- player inventory: x = 8 + 18*col, y = 84 + 18*row (rows 0-2); hotbar y = 142 (all listed in sprite_map.json)

## container/wireless_energy_transmitter_channels

`assets/adaptivetools/textures/gui/container/wireless_energy_transmitter_channels_dark.png` / `assets/adaptivetools/textures/gui/container/wireless_energy_transmitter_channels_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 176 | 182 |  |
| row_normal | 0 | 184 | 144 | 22 |  |
| row_hover | 0 | 206 | 144 | 22 |  |
| row_selected | 0 | 228 | 144 | 22 |  |
| scroll_handle | 176 | 0 | 12 | 15 |  |
| scroll_handle_hover | 190 | 0 | 12 | 15 |  |
| scroll_handle_disabled | 204 | 0 | 12 | 15 |  |
| small_bar_empty | 176 | 20 | 60 | 6 |  |
| small_bar_fill | 176 | 28 | 58 | 4 | draw at small bar +1,+1; crop from right |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 160 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| list_frame | 7 | 17 | 146 | 134 |  |
| list_interior | 8 | 18 | 144 | 132 | 6 rows x 22px; row i at (8, 18+22*i) |
| row_0 | 8 | 18 | 144 | 22 |  |
| row_1 | 8 | 40 | 144 | 22 |  |
| row_2 | 8 | 62 | 144 | 22 |  |
| row_3 | 8 | 84 | 144 | 22 |  |
| row_4 | 8 | 106 | 144 | 22 |  |
| row_5 | 8 | 128 | 144 | 22 |  |
| scroll_track | 155 | 17 | 14 | 134 |  |
| scroll_handle_travel | 156 | 18 | 12 | 132 | handle x=156, y from 18 to 135 |
| button_left_suggested | 7 | 155 | 80 | 20 | widgets button (e.g. New / Select) |
| button_right_suggested | 89 | 155 | 80 | 20 | widgets button (e.g. Back) |
| row_small_bar (relative to row) | 5 | 13 | 60 | 6 | blit small_bar_empty, then small_bar_fill at +1,+1 |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 148 | 8 | code-drawn screen title |
| row_name (relative to row) | 5 | 3 | 134 | 8 | relative to row origin |
| row_status (relative to row) | 70 | 12 | 70 | 8 | relative to row origin |

## container/wireless_energy_transmitter_create_channel

`assets/adaptivetools/textures/gui/container/wireless_energy_transmitter_create_channel_dark.png` / `assets/adaptivetools/textures/gui/container/wireless_energy_transmitter_create_channel_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 176 | 98 |  |
| button_normal | 0 | 100 | 78 | 20 |  |
| button_hover | 0 | 122 | 78 | 20 |  |
| button_disabled | 0 | 144 | 78 | 20 |  |
| name_field_focused | 0 | 166 | 162 | 16 | draw over name_field when focused |
| toggle_private | 176 | 0 | 20 | 20 |  |
| toggle_private_hover | 198 | 0 | 20 | 20 |  |
| toggle_public | 176 | 22 | 20 | 20 |  |
| toggle_public_hover | 198 | 22 | 20 | 20 |  |
| icon_create | 176 | 44 | 10 | 9 | optional icon, check |
| icon_cancel | 188 | 44 | 10 | 10 | optional icon, X |
| icon_create_disabled | 202 | 44 | 9 | 8 |  |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 160 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| name_field | 7 | 18 | 162 | 16 |  |
| toggle_pos | 7 | 40 | 20 | 20 | blit toggle_private / toggle_public here |
| create_button_pos | 7 | 70 | 78 | 20 |  |
| cancel_button_pos | 91 | 70 | 78 | 20 |  |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 148 | 8 | code-drawn screen title |
| name_field_text | 11 | 22 | 154 | 8 |  |
| toggle_label | 31 | 46 | 138 | 8 |  |
| create_label | 9 | 76 | 74 | 8 | centered in button |
| cancel_label | 93 | 76 | 74 | 8 | centered in button |

## container/machine_receiver

`assets/adaptivetools/textures/gui/container/machine_receiver_dark.png` / `assets/adaptivetools/textures/gui/container/machine_receiver_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 176 | 88 |  |
| arrow_left | 176 | 0 | 12 | 16 |  |
| arrow_left_hover | 190 | 0 | 12 | 16 |  |
| arrow_right | 204 | 0 | 12 | 16 |  |
| arrow_right_hover | 218 | 0 | 12 | 16 |  |
| mode_in | 176 | 18 | 20 | 20 |  |
| mode_in_hover | 198 | 18 | 20 | 20 |  |
| mode_out | 176 | 40 | 20 | 20 |  |
| mode_out_hover | 198 | 40 | 20 | 20 |  |
| mode_auto | 176 | 62 | 20 | 20 |  |
| mode_auto_hover | 198 | 62 | 20 | 20 |  |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 160 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| arrow_left_pos | 7 | 18 | 12 | 16 |  |
| arrow_right_pos | 157 | 18 | 12 | 16 |  |
| channel_field | 21 | 18 | 134 | 16 |  |
| speed_field | 7 | 38 | 162 | 14 |  |
| mode_button_pos | 149 | 58 | 20 | 20 |  |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 148 | 8 | code-drawn screen title |
| channel_name | 25 | 22 | 126 | 8 |  |
| speed_line | 10 | 41 | 156 | 8 |  |
| mode_label | 8 | 64 | 136 | 8 |  |

## container/field_generator

`assets/adaptivetools/textures/gui/container/field_generator_dark.png` / `assets/adaptivetools/textures/gui/container/field_generator_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 176 | 166 |  |
| minus | 176 | 0 | 16 | 16 |  |
| minus_hover | 194 | 0 | 16 | 16 |  |
| plus | 176 | 18 | 16 | 16 |  |
| plus_hover | 194 | 18 | 16 | 16 |  |
| power_off | 176 | 36 | 20 | 20 |  |
| power_off_hover | 198 | 36 | 20 | 20 |  |
| power_on | 176 | 58 | 20 | 20 |  |
| power_on_hover | 198 | 58 | 20 | 20 |  |
| energy_fill_h | 0 | 168 | 160 | 12 |  |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 160 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| minus_pos | 7 | 18 | 16 | 16 |  |
| plus_pos | 73 | 18 | 16 | 16 |  |
| range_readout | 25 | 18 | 46 | 16 |  |
| power_button_pos | 149 | 16 | 20 | 20 |  |
| energy_bar_frame | 7 | 40 | 162 | 14 |  |
| energy_bar_interior | 8 | 41 | 160 | 12 | blit energy_fill_h, crop from right |
| player_inventory | 7 | 83 | 162 | 54 |  |
| hotbar | 7 | 141 | 162 | 18 |  |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 148 | 8 | code-drawn screen title |
| inventory_label | 8 | 72 | 80 | 8 |  |
| range_value | 28 | 22 | 40 | 8 |  |
| range_label | 93 | 22 | 52 | 8 |  |
| status_line | 8 | 58 | 160 | 8 |  |

### Slots (item top-left)

- player inventory: x = 8 + 18*col, y = 84 + 18*row (rows 0-2); hotbar y = 142 (all listed in sprite_map.json)

## cable_config

`assets/adaptivetools/textures/gui/cable_config_dark.png` / `assets/adaptivetools/textures/gui/cable_config_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 126 | 106 |  |
| side_button_normal | 128 | 0 | 20 | 20 |  |
| side_button_hover | 150 | 0 | 20 | 20 |  |
| side_button_selected | 172 | 0 | 20 | 20 |  |
| state_in | 128 | 22 | 13 | 13 | 12x12 icon + 1px shadow; draw at button +4,+4 |
| state_out | 144 | 22 | 13 | 13 | 12x12 icon + 1px shadow; draw at button +4,+4 |
| state_both | 160 | 22 | 13 | 13 | 12x12 icon + 1px shadow; draw at button +4,+4 |
| state_none | 176 | 22 | 13 | 13 | 12x12 icon + 1px shadow; draw at button +4,+4 |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 110 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| side_up_button | 41 | 18 | 20 | 20 | state icon at +4,+4 |
| side_west_button | 17 | 42 | 20 | 20 | state icon at +4,+4 |
| side_north_button | 41 | 42 | 20 | 20 | state icon at +4,+4 |
| side_east_button | 65 | 42 | 20 | 20 | state icon at +4,+4 |
| side_south_button | 89 | 42 | 20 | 20 | state icon at +4,+4 |
| side_down_button | 41 | 66 | 20 | 20 | state icon at +4,+4 |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 98 | 8 | code-drawn screen title |
| legend_line | 8 | 92 | 110 | 8 |  |

## tool_settings

`assets/adaptivetools/textures/gui/tool_settings_dark.png` / `assets/adaptivetools/textures/gui/tool_settings_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| panel | 0 | 0 | 176 | 210 |  |
| toggle_off | 176 | 0 | 20 | 10 |  |
| toggle_off_hover | 198 | 0 | 20 | 10 |  |
| toggle_on | 176 | 12 | 20 | 10 |  |
| toggle_on_hover | 198 | 12 | 20 | 10 |  |
| ability_row_hover | 0 | 212 | 102 | 14 | draw at ability_row_i; then toggle on top |
| xp_fill | 0 | 228 | 160 | 5 |  |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_toggle_suggested | 160 | 4 | 12 | 12 | suggested spot for the widgets mode toggle (sun/moon) |
| ability_list_frame | 7 | 17 | 104 | 86 |  |
| ability_row_0 | 8 | 18 | 102 | 14 |  |
| ability_toggle_0 | 87 | 20 | 20 | 10 |  |
| ability_row_1 | 8 | 32 | 102 | 14 |  |
| ability_toggle_1 | 87 | 34 | 20 | 10 |  |
| ability_row_2 | 8 | 46 | 102 | 14 |  |
| ability_toggle_2 | 87 | 48 | 20 | 10 |  |
| ability_row_3 | 8 | 60 | 102 | 14 |  |
| ability_toggle_3 | 87 | 62 | 20 | 10 |  |
| ability_row_4 | 8 | 74 | 102 | 14 |  |
| ability_toggle_4 | 87 | 76 | 20 | 10 |  |
| ability_row_5 | 8 | 88 | 102 | 14 |  |
| ability_toggle_5 | 87 | 90 | 20 | 10 |  |
| points_box | 115 | 17 | 54 | 16 |  |
| void_filter_grid | 115 | 46 | 54 | 54 |  |
| xp_bar_frame | 7 | 106 | 162 | 7 |  |
| xp_bar_interior | 8 | 107 | 160 | 5 | blit xp_fill, crop from right |
| player_inventory | 7 | 127 | 162 | 54 |  |
| hotbar | 7 | 185 | 162 | 18 |  |

### Text areas (code-drawn)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| title | 8 | 6 | 148 | 8 | code-drawn screen title |
| inventory_label | 8 | 116 | 80 | 8 |  |
| ability_name_0 | 11 | 21 | 74 | 8 |  |
| ability_name_1 | 11 | 35 | 74 | 8 |  |
| ability_name_2 | 11 | 49 | 74 | 8 |  |
| ability_name_3 | 11 | 63 | 74 | 8 |  |
| ability_name_4 | 11 | 77 | 74 | 8 |  |
| ability_name_5 | 11 | 91 | 74 | 8 |  |
| points_value | 118 | 21 | 48 | 8 |  |
| void_filter_label | 115 | 37 | 54 | 8 |  |

### Slots (item top-left)

- void_filter_0: (116, 47)
- void_filter_1: (134, 47)
- void_filter_2: (152, 47)
- void_filter_3: (116, 65)
- void_filter_4: (134, 65)
- void_filter_5: (152, 65)
- void_filter_6: (116, 83)
- void_filter_7: (134, 83)
- void_filter_8: (152, 83)
- player inventory: x = 8 + 18*col, y = 128 + 18*row (rows 0-2); hotbar y = 186 (all listed in sprite_map.json)

## hud_energy_bar

`assets/adaptivetools/textures/gui/hud_energy_bar_dark.png` / `assets/adaptivetools/textures/gui/hud_energy_bar_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| bar_empty | 0 | 0 | 82 | 7 | rounded 1px outline; interior (1,1,80,5) |
| bar_fill | 0 | 8 | 80 | 5 | draw at bar +1,+1; crop from right |

### Panel regions (screen-relative to panel origin)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| bar_interior | 1 | 1 | 80 | 5 |  |

## widgets

`assets/adaptivetools/textures/gui/widgets_dark.png` / `assets/adaptivetools/textures/gui/widgets_light.png`

### Sprites (UV on texture)

| name | x | y | w | h | note |
|---|---|---|---|---|---|
| mode_sun | 0 | 0 | 12 | 12 |  |
| mode_sun_hover | 14 | 0 | 12 | 12 |  |
| mode_moon | 28 | 0 | 12 | 12 |  |
| mode_moon_hover | 42 | 0 | 12 | 12 |  |
| button_normal | 0 | 14 | 200 | 20 | 9-slice: 2px border |
| button_hover | 0 | 36 | 200 | 20 | 9-slice: 2px border |
| button_disabled | 0 | 58 | 200 | 20 | 9-slice: 2px border |
| slot_frame | 0 | 80 | 18 | 18 | item at +1,+1 |
