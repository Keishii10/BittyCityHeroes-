package com.example.bittycity.assets

enum class AssetSource {
    BUNDLED_REPO_PNG,
    PROCEDURAL_PLACEHOLDER
}

enum class UiAsset(val assetPath: String, val originalRepoFile: String) {
    BLUE_BTN_RECT_GLOSS("bitty_city/ui_blue_btn_rect_gloss.png", "BittyCityAssets_PNG_Blue_Double_button_rectangle_depth_gloss.png"),
    BLUE_BTN_RECT_FLAT("bitty_city/ui_blue_btn_rect_flat.png", "BittyCityAssets_PNG_Blue_Double_button_rectangle_depth_flat.png"),
    BLUE_BTN_ROUND_GLOSS("bitty_city/ui_blue_btn_round_gloss.png", "BittyCityAssets_PNG_Blue_Double_button_round_depth_gloss.png"),
    BLUE_BTN_SQUARE_GLOSS("bitty_city/ui_blue_btn_square_gloss.png", "BittyCityAssets_PNG_Blue_Double_button_square_depth_gloss.png"),
    BLUE_BTN_SQUARE_FLAT("bitty_city/ui_blue_btn_square_flat.png", "BittyCityAssets_PNG_Blue_Double_button_square_depth_flat.png"),
    BLUE_BAR_ROUND("bitty_city/ui_blue_bar_round_gloss.png", "BittyCityAssets_PNG_Blue_Double_bar_round_gloss_large.png"),
    BLUE_STAR("bitty_city/ui_blue_star.png", "BittyCityAssets_PNG_Blue_Double_star.png"),
    BLUE_STAR_OUTLINE("bitty_city/ui_blue_star_outline.png", "BittyCityAssets_PNG_Blue_Double_star_outline.png"),
    BLUE_ARROW_N("bitty_city/ui_blue_arrow_n.png", "BittyCityAssets_PNG_Blue_Double_arrow_basic_n.png"),
    BLUE_ARROW_S("bitty_city/ui_blue_arrow_s.png", "BittyCityAssets_PNG_Blue_Double_arrow_basic_s.png"),
    GREEN_BTN_RECT_GLOSS("bitty_city/ui_green_btn_rect_gloss.png", "BittyCityAssets_PNG_Green_Double_button_rectangle_depth_gloss.png"),
    GREEN_BTN_ROUND_GLOSS("bitty_city/ui_green_btn_round_gloss.png", "BittyCityAssets_PNG_Green_Double_button_round_depth_gloss.png"),
    GREEN_BTN_SQUARE_GLOSS("bitty_city/ui_green_btn_square_gloss.png", "BittyCityAssets_PNG_Green_Double_button_square_depth_gloss.png"),
    GREEN_BAR_ROUND("bitty_city/ui_green_bar_round_gloss.png", "BittyCityAssets_PNG_Green_Double_bar_round_gloss_large.png"),
    GREEN_STAR("bitty_city/ui_green_star.png", "BittyCityAssets_PNG_Green_Double_star.png"),
    GREY_BTN_RECT_FLAT("bitty_city/ui_grey_btn_rect_flat.png", "BittyCityAssets_PNG_Grey_Double_button_rectangle_depth_flat.png"),
    GREY_BTN_ROUND_FLAT("bitty_city/ui_grey_btn_round_flat.png", "BittyCityAssets_PNG_Grey_Double_button_round_depth_flat.png"),
    GREY_BTN_SQUARE_FLAT("bitty_city/ui_grey_btn_square_flat.png", "BittyCityAssets_PNG_Grey_Double_button_square_depth_flat.png"),
    PANEL_GLASS("bitty_city/ui_panel_glass.png", "BittyCityAssets_PNG_Extra_Double_panel_glass.png"),
    PANEL_GLASS_NOTCHES("bitty_city/ui_panel_glass_notches.png", "BittyCityAssets_PNG_Extra_Double_panel_glass_notches.png"),
    PANEL_RECT("bitty_city/ui_panel_rect.png", "BittyCityAssets_PNG_Extra_Double_panel_rectangle.png"),
    PANEL_SQUARE("bitty_city/ui_panel_square.png", "BittyCityAssets_PNG_Extra_Double_panel_square.png"),
    BAR_SHADOW_ROUND("bitty_city/ui_bar_shadow_round.png", "BittyCityAssets_PNG_Extra_Double_bar_shadow_round_large.png"),
    ICON_PLAY_LIGHT("bitty_city/ui_icon_play_light.png", "BittyCityAssets_PNG_Extra_Double_icon_play_light.png"),
    ICON_REPEAT_LIGHT("bitty_city/ui_icon_repeat_light.png", "BittyCityAssets_PNG_Extra_Double_icon_repeat_light.png"),
    ICON_ARROW_UP_LIGHT("bitty_city/ui_icon_arrow_up_light.png", "BittyCityAssets_PNG_Extra_Double_icon_arrow_up_light.png"),
    ICON_ARROW_DOWN_LIGHT("bitty_city/ui_icon_arrow_down_light.png", "BittyCityAssets_PNG_Extra_Double_icon_arrow_down_light.png"),
    CROSSHAIR("bitty_city/ui_crosshair.png", "BittyCityAssets_PNG_Extra_Double_crosshair_b.png")
}

data class AssetEntry(
    val id: String,
    val source: AssetSource,
    val pathOrKey: String,
    val note: String = ""
)

/**
 * Central asset mapping registry.
 * Verified repository sprites (Kenney CC0 UI & Enemies sheets) load straight from bundled PNGs.
 * City environment tiles, buildings, props, and modular hero base layers use modular procedural
 * pixel-art generators because the 1,000-file repository import ended alphabetically at
 * BittyCityAssets_PNG_Grey_Double_button_square_flat.png.
 * Dropping a PNG into assets/bitty_city/ and updating its AssetEntry swaps it cleanly.
 */
object AssetRegistry {
    const val ENEMIES_TILEMAP_PATH = "bitty_city/enemies_tilemap_packed.png"
    const val ENEMY_TILE_PX = 24
    const val ENEMY_COLS = 4
    const val ENEMY_ROWS = 4

    val manifest: List<AssetEntry> = listOf(
        AssetEntry("enemies_sheet", AssetSource.BUNDLED_REPO_PNG, ENEMIES_TILEMAP_PATH, "4x4 24px Kenney Enemies"),
        AssetEntry("city_tiles", AssetSource.PROCEDURAL_PLACEHOLDER, "CityTileArt", "Swap with 24px tile PNGs"),
        AssetEntry("city_buildings", AssetSource.PROCEDURAL_PLACEHOLDER, "CityStructureArt", "Swap with 2.5D building PNGs"),
        AssetEntry("city_props", AssetSource.PROCEDURAL_PLACEHOLDER, "CityPropArt", "Swap with prop PNGs"),
        AssetEntry("hero_modular", AssetSource.PROCEDURAL_PLACEHOLDER, "HeroSpriteRenderer", "Swap with modular 24px parts")
    ) + UiAsset.entries.map {
        AssetEntry(it.name.lowercase(), AssetSource.BUNDLED_REPO_PNG, it.assetPath, it.originalRepoFile)
    }
}
