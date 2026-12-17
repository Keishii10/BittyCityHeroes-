# Bitty City

**Bitty City** is a colorful, customizable, top-down 2.5D pixel-art superhero city sandbox built with **Kotlin** and **Jetpack Compose**.

## Core Features
- **Explorable 2.5D City (`CityMapBuilder`, `CityWorldRenderer`)**: A 56×48-tile Downtown neighborhood featuring six districts and landmarks (*Starlight Plaza*, *Hero HQ — Aegis Spire*, *Emerald Park*, *Beacon Heights*, *Sunset Market*, and *Civic Court*), roads, crosswalks, a pond with a wooden bridge, 10 modular 2.5D building archetypes, environmental props, roaming animated critters, and elevation-aware depth sorting.
- **Character Creation & Direct Pixel-Art Studio (`CharacterCreatorScreen`, `PixelEditorCanvas`, `HeroSpriteRenderer`)**:
  - Name, gender presentation, **6 distinct body silhouettes** (Average, Slim, Athletic, Broad, Curvy, Stocky), height/overall size/head ratio sliders, skin tones, and eye styles.
  - **8 modular clothing & gear categories** (Hair, Headwear, Tops, Bottoms, Shoes, Gloves, Capes/Wings, Accessories) with customizable colors that dynamically fit every body shape.
  - **Zoomed-in 24×24 pixel-art editor** with Brush (1px/2px), Eraser (Restore Base or Transparent cutout), Flood Fill, Eyedropper, Mirror X, Pan & Zoom (100%–300%), Grid toggle, Front/Side/Back views, 28-color palette, and Undo/Redo history.
  - Offline atomic JSON saving (`CharacterRepository`, `CharacterSerializer`) preserving body settings, outfits, and sparse pixel edits without modifying source assets.
- **Movement, Super Speed & Free Flight (`GameEngine`, `AbilitySystem`, `CollisionSystem`, `CameraController`)**:
  - Smooth walking, running, jumping (with coyote time and landing squash-and-stretch), and toggleable/hold **Super Speed** with afterimage trails.
  - Toggleable **Free Flight** with independent **Ascend/Descend** elevation control, hovering, dynamic camera zoom-out, shrinking ground and rooftop shadows, subtle dashed altitude tether, and rooftop landings.
- **Touch & Keyboard Controls**:
  - **Touch**: Multi-touch virtual joystick, Jump, Fly/Land toggle, Speed toggle, Ascend/Descend hold buttons, minimap toggle, and altitude gauge.
  - **Keyboard**: `WASD` / Arrow keys (move), `Space` (jump), `Shift` (hold for Super Speed), `F` (toggle Free Flight), `E` / `Q` (ascend/descend), `Esc` (menu).

## Assets & Expansion
- All asset mappings live in `com.example.bittycity.assets.AssetRegistry`.
- Verified **Kenney CC0** UI buttons/panels/bars and the 4×4 `24×24` Enemies tilesheet from the imported repository are bundled directly in `app/src/main/assets/bitty_city/`.
- Because the initial 1,000-file repository import truncated alphabetically at `BittyCityAssets_PNG_Grey_Double_button_square_flat.png`, missing environment tiles, buildings, props, and modular hero base layers are rendered via cohesive procedural `24×24`-scale pixel-art generators ready to swap for PNG assets later.
