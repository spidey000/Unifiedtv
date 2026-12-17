"""Integration guards for provider availability, dialog opening and TV focus."""
import unittest
from pathlib import Path

JAVA = Path(__file__).resolve().parents[1] / "launcher/app/src/main/java/com/gathin/tvhome"


class ProviderNavigationTests(unittest.TestCase):
    def test_provider_names_share_watch_caption_without_title_lookup(self):
        source = (JAVA / "UnifiedCatalogActivity.java").read_text()
        badge = source.split("private void loadProviderName(")[1].split("private void finishCarousel")[0]
        self.assertIn("badgeProvider(this, media)", badge)
        self.assertNotIn("UnifiedCatalogRoute.resolve(", badge)
        self.assertNotIn("UnifiedCatalogApi.logo(", badge)
        self.assertNotIn("providerIcon(", source)
        self.assertEqual(source.count('providerName(caption, "")'), 2)
        self.assertIn("providerName(copy, item.source)", source)
        self.assertIn("singleLine(name, 9, StreamUi.WHITE, true)", source)
        self.assertIn("label.setText(provider.name)", badge)
        settings = (JAVA / "UnifiedCatalogSettingsActivity.java").read_text()
        self.assertNotIn("Icono de la app", settings)

    def test_catalog_entry_prioritizes_content_and_skips_dots(self):
        source = (JAVA / "UnifiedCatalogActivity.java").read_text()
        entry = source.split("private void enterCatalog(")[1].split("private void shelfFinished")[0]
        self.assertLess(entry.index("loadingHero"), entry.index("spotlightState.watch"))
        self.assertLess(entry.index("firstContentCard"), entry.index("reload.requestFocus"))
        self.assertIn("loadingShelves > 0", entry)
        self.assertIn("origin.isFocused()", source)
        self.assertIn("dot.setFocusable(false)", source)
        self.assertNotIn("dot.setFocusable(true)", source)

    def test_dialog_open_uses_lifecycle_instead_of_window_focus(self):
        source = (JAVA / "UnifiedCatalogActivity.java").read_text()
        opening = source.split("private void openMedia(")[1].split("private String kindAndYear")[0]
        self.assertNotIn("hasWindowFocus()", opening)
        self.assertIn("!resumed", opening)
        self.assertIn("resumed = false", source)
        self.assertIn("resumed = true", source)

    def test_column_mode_has_no_horizontal_scroll_container(self):
        source = (JAVA / "UnifiedCatalogActivity.java").read_text()
        columns = source.split("private void columnCatalog(")[1].split("private TextView providerName")[0]
        self.assertNotIn("HorizontalScrollView", columns)
        self.assertIn("categories.setColumnCount(3)", columns)
        self.assertIn("category / 3", columns)
        self.assertIn("category % 3", columns)

    def test_nuvio_is_migrated_to_fallback_provider(self):
        prefs = (JAVA / "UnifiedCatalogPrefs.java").read_text()
        players = (JAVA / "UnifiedPlaybackApps.java").read_text()
        route = (JAVA / "UnifiedCatalogRoute.java").read_text()
        self.assertIn('getBoolean("playback_source_nuvio", true)', prefs)
        self.assertNotIn('new Known("nuvio"', players)
        fallback = route.split("if (eligible.isEmpty())")[1].split("} else {")[0]
        self.assertIn("nuvioUri(media.type, media.id)", fallback)
        self.assertIn('intent.putExtra("source", "30")', route)
        self.assertIn("intent.setComponent(launcher.getComponent())", route)
