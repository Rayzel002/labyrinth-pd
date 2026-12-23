import unittest

from PIL import Image

import px

SPEC = """
; two frames, three colours
size 4 3
palette
. transparent
A #ff0000
B #00ff00
frame idle
.AA.
ABBA
.AA.
frame blink
.AA.
AAAA
.AA.
"""

RED = (255, 0, 0, 255)
GREEN = (0, 255, 0, 255)
CLEAR = (0, 0, 0, 0)


class ParseSpecTest(unittest.TestCase):

    def test_reads_size_palette_and_frames(self):
        spec = px.parse_spec(SPEC)

        self.assertEqual((4, 3), (spec.width, spec.height))
        self.assertEqual(RED, spec.palette["A"])
        self.assertEqual(CLEAR, spec.palette["."])
        self.assertEqual(["idle", "blink"], [name for name, _ in spec.frames])

    def test_rejects_a_symbol_missing_from_the_palette(self):
        broken = SPEC.replace("ABBA", "AXBA")

        with self.assertRaises(px.SpecError) as raised:
            px.parse_spec(broken)

        self.assertIn("X", str(raised.exception))
        self.assertIn("idle", str(raised.exception))

    def test_rejects_a_row_of_the_wrong_width(self):
        broken = SPEC.replace("ABBA", "ABB")

        with self.assertRaises(px.SpecError):
            px.parse_spec(broken)

    def test_rejects_a_frame_with_too_few_rows(self):
        broken = SPEC.replace(".AA.\nframe blink", "frame blink")

        with self.assertRaises(px.SpecError):
            px.parse_spec(broken)

    def test_accepts_an_alpha_channel_in_a_colour(self):
        spec = px.parse_spec(SPEC.replace("#00ff00", "#00ff0080"))

        self.assertEqual((0, 255, 0, 128), spec.palette["B"])


class RenderTest(unittest.TestCase):

    def test_lays_frames_out_left_to_right(self):
        image = px.render_spec(px.parse_spec(SPEC))

        self.assertEqual((8, 3), image.size)
        self.assertEqual(CLEAR, image.getpixel((0, 0)))
        self.assertEqual(GREEN, image.getpixel((1, 1)))
        self.assertEqual(RED, image.getpixel((5, 1)))

    def test_wraps_frames_into_rows_when_columns_are_limited(self):
        image = px.render_spec(px.parse_spec(SPEC), columns=1)

        self.assertEqual((4, 6), image.size)
        self.assertEqual(RED, image.getpixel((1, 4)))


class DumpTest(unittest.TestCase):

    def test_dumping_a_rendered_sheet_and_rendering_it_again_gives_the_same_pixels(self):
        original = px.render_spec(px.parse_spec(SPEC))

        text = px.dump_image(original, 4, 3)
        again = px.render_spec(px.parse_spec(text))

        self.assertEqual(original.size, again.size)
        self.assertEqual(original.tobytes(), again.tobytes())

    def test_dump_can_select_single_frames(self):
        original = px.render_spec(px.parse_spec(SPEC))

        spec = px.parse_spec(px.dump_image(original, 4, 3, frames=[1]))

        self.assertEqual(1, len(spec.frames))
        self.assertEqual("AAAA".replace("A", spec.frames[0][1][1][0]), spec.frames[0][1][1])


class LintTest(unittest.TestCase):

    def test_a_clean_sprite_has_no_findings(self):
        image = px.render_spec(px.parse_spec(SPEC))

        self.assertEqual([], px.lint(image, 4, 3))

    def test_reports_a_stray_pixel_with_no_neighbours(self):
        image = Image.new("RGBA", (5, 5), CLEAR)
        image.putpixel((0, 0), RED)
        image.putpixel((1, 0), RED)
        image.putpixel((4, 4), RED)

        findings = px.lint(image, 5, 5)

        self.assertEqual(1, len(findings))
        self.assertIn("stray", findings[0])
        self.assertIn("(4, 4)", findings[0])

    def test_reports_half_transparent_pixels(self):
        image = px.render_spec(px.parse_spec(SPEC.replace("#00ff00", "#00ff0080")))

        findings = px.lint(image, 4, 3)

        self.assertTrue(any("transparent" in finding for finding in findings))

    def _outlined_block(self, outline):
        image = Image.new("RGBA", (5, 5), CLEAR)
        for x in range(5):
            for y in range(5):
                if x in (0, 4) or y in (0, 4):
                    if (x, y) not in ((0, 0), (0, 4), (4, 0), (4, 4)):
                        image.putpixel((x, y), outline)
                else:
                    image.putpixel((x, y), RED)
        return image

    def test_item_outline_allows_a_half_transparent_black_edge(self):
        image = self._outlined_block((0, 0, 0, 0x66))

        self.assertEqual([], px.lint(image, 5, 5, item_outline=True))
        self.assertTrue(any("transparent" in f for f in px.lint(image, 5, 5)))

    def test_item_outline_still_reports_half_transparent_colour_inside(self):
        image = self._outlined_block((0, 0, 0, 0x66))
        image.putpixel((2, 2), (0, 255, 0, 0x80))

        findings = px.lint(image, 5, 5, item_outline=True)

        self.assertTrue(any("transparent" in f for f in findings))

    def test_item_outline_rejects_a_half_transparent_coloured_edge(self):
        image = self._outlined_block((255, 0, 0, 0x66))

        findings = px.lint(image, 5, 5, item_outline=True)

        self.assertTrue(any("transparent" in f for f in findings))

    def test_only_files_under_art_items_get_the_item_outline_rule(self):
        self.assertTrue(px.is_item_art("art/items/essence_icons.px"))
        self.assertTrue(px.is_item_art("C:\\repo\\art\\items\\x.png"))
        self.assertFalse(px.is_item_art("art/town/tiles.px"))
        self.assertFalse(px.is_item_art("art/_preview/x.png"))

    def test_reports_too_many_colours_in_a_frame(self):
        image = px.render_spec(px.parse_spec(SPEC))

        findings = px.lint(image, 4, 3, max_colours=1)

        self.assertTrue(any("colours" in finding for finding in findings))

    def test_reports_colours_that_are_not_in_the_reference_palette(self):
        image = px.render_spec(px.parse_spec(SPEC))

        findings = px.lint(image, 4, 3, palette=[RED])

        self.assertTrue(any("#00ff00" in finding for finding in findings))


class PaletteTest(unittest.TestCase):

    def test_extracts_opaque_colours_most_used_first(self):
        image = px.render_spec(px.parse_spec(SPEC))

        self.assertEqual([RED, GREEN], px.extract_palette(image))

    def test_quantize_moves_each_pixel_to_the_nearest_palette_colour(self):
        image = Image.new("RGBA", (2, 1), CLEAR)
        image.putpixel((0, 0), (250, 10, 10, 255))

        result = px.quantize_to(image, [RED, GREEN])

        self.assertEqual(RED, result.getpixel((0, 0)))
        self.assertEqual(CLEAR, result.getpixel((1, 0)))


class StatsTest(unittest.TestCase):

    def test_reports_bounding_box_and_colour_count_per_frame(self):
        image = px.render_spec(px.parse_spec(SPEC))

        stats = px.frame_stats(image, 4, 3)

        self.assertEqual(2, len(stats))
        self.assertEqual((0, 0, 4, 3), stats[0]["bbox"])
        self.assertEqual(2, stats[0]["colours"])
        self.assertEqual(1, stats[1]["colours"])

    def test_an_empty_frame_has_no_bounding_box(self):
        image = Image.new("RGBA", (4, 3), CLEAR)

        stats = px.frame_stats(image, 4, 3)

        self.assertIsNone(stats[0]["bbox"])


class NearDuplicateTest(unittest.TestCase):

    def test_reports_two_colours_closer_than_the_threshold(self):
        image = Image.new("RGBA", (3, 1), CLEAR)
        image.putpixel((0, 0), (10, 10, 10, 255))
        image.putpixel((1, 0), (12, 11, 10, 255))
        image.putpixel((2, 0), (200, 0, 0, 255))

        pairs = px.near_duplicates(image, threshold=8)

        self.assertEqual([((10, 10, 10, 255), (12, 11, 10, 255))], pairs)

    def test_distinct_colours_are_not_reported(self):
        image = px.render_spec(px.parse_spec(SPEC))

        self.assertEqual([], px.near_duplicates(image, threshold=8))

    def test_lint_includes_near_duplicates_when_asked(self):
        image = Image.new("RGBA", (2, 1), CLEAR)
        image.putpixel((0, 0), (10, 10, 10, 255))
        image.putpixel((1, 0), (12, 11, 10, 255))

        findings = px.lint(image, 2, 1, near_duplicate=8)

        self.assertTrue(any("near-duplicate" in finding for finding in findings))


class ColourShareTest(unittest.TestCase):

    def test_stats_report_the_share_of_the_most_used_colour(self):
        image = px.render_spec(px.parse_spec(SPEC))

        stats = px.frame_stats(image, 4, 3)

        self.assertEqual(0.75, stats[0]["top_colour_share"])
        self.assertEqual(1.0, stats[1]["top_colour_share"])


class DiffTest(unittest.TestCase):

    def test_counts_the_pixels_that_differ(self):
        before = px.render_spec(px.parse_spec(SPEC))
        after = before.copy()
        after.putpixel((0, 0), RED)
        after.putpixel((1, 1), RED)

        self.assertEqual(2, px.diff_count(before, after))

    def test_identical_images_differ_by_zero(self):
        image = px.render_spec(px.parse_spec(SPEC))

        self.assertEqual(0, px.diff_count(image, image.copy()))

    def test_images_of_different_sizes_are_rejected(self):
        with self.assertRaises(ValueError):
            px.diff_count(Image.new("RGBA", (2, 2)), Image.new("RGBA", (3, 2)))


class SilhouetteTest(unittest.TestCase):

    def test_every_opaque_pixel_becomes_one_colour(self):
        image = px.render_spec(px.parse_spec(SPEC))

        shape = px.silhouette(image, (5, 5, 5, 255))

        self.assertEqual((5, 5, 5, 255), shape.getpixel((1, 1)))
        self.assertEqual((5, 5, 5, 255), shape.getpixel((1, 0)))
        self.assertEqual(CLEAR, shape.getpixel((0, 0)))


LAYOUT = """
; a 3 by 2 scene
tile 4 3
atlas a some/path.px
legend
. none
x a:idle
y a:blink
layer ground
xy.
.xx
layer top
..y
...
"""


class ComposeTest(unittest.TestCase):

    def setUp(self):
        self.atlases = {"a": px.parse_spec(SPEC)}

    def test_reads_tile_size_atlases_legend_and_layers(self):
        layout = px.parse_layout(LAYOUT)

        self.assertEqual((4, 3), (layout.tile_width, layout.tile_height))
        self.assertEqual({"a": "some/path.px"}, layout.atlases)
        self.assertEqual(("a", "idle"), layout.legend["x"])
        self.assertIsNone(layout.legend["."])
        self.assertEqual(["ground", "top"], [name for name, _ in layout.layers])

    def test_draws_each_frame_at_its_tile_position(self):
        image = px.compose(px.parse_layout(LAYOUT), self.atlases)

        self.assertEqual((12, 6), image.size)
        self.assertEqual(GREEN, image.getpixel((1, 1)))
        self.assertEqual(RED, image.getpixel((5, 1)))
        self.assertEqual(CLEAR, image.getpixel((1, 4)))
        self.assertEqual(GREEN, image.getpixel((5, 4)))

    def test_later_layers_draw_over_earlier_ones(self):
        image = px.compose(px.parse_layout(LAYOUT), self.atlases)

        self.assertEqual(RED, image.getpixel((9, 1)))

    def test_can_draw_only_the_chosen_layers(self):
        image = px.compose(px.parse_layout(LAYOUT), self.atlases, layers=["top"])

        self.assertEqual(CLEAR, image.getpixel((1, 1)))
        self.assertEqual(RED, image.getpixel((9, 1)))

    def test_a_frame_larger_than_a_tile_is_anchored_at_its_top_left_tile(self):
        tall = px.parse_spec("size 4 6\npalette\nA #ff0000\nframe post\n" + "AAAA\n" * 6)
        layout = px.parse_layout("tile 4 3\natlas t x.px\nlegend\n. none\np t:post\nlayer only\np.\n..\n")

        image = px.compose(layout, {"t": tall})

        self.assertEqual(RED, image.getpixel((0, 5)))
        self.assertEqual(CLEAR, image.getpixel((4, 5)))

    def test_rejects_a_character_missing_from_the_legend(self):
        with self.assertRaises(px.SpecError):
            px.parse_layout(LAYOUT.replace("xy.", "xq."))

    def test_rejects_a_frame_the_atlas_does_not_have(self):
        layout = px.parse_layout(LAYOUT.replace("a:blink", "a:missing"))

        with self.assertRaises(px.SpecError):
            px.compose(layout, self.atlases)

    def test_rejects_rows_of_different_widths(self):
        with self.assertRaises(px.SpecError):
            px.parse_layout(LAYOUT.replace(".xx", ".x"))


class PreviewTest(unittest.TestCase):

    def test_places_images_side_by_side_scaled_on_a_background(self):
        first = px.render_spec(px.parse_spec(SPEC))
        second = Image.new("RGBA", (4, 3), CLEAR)

        preview = px.preview([first, second], scale=2, background=(10, 20, 30, 255), gap=1)

        self.assertEqual(((8 + 1 + 4) * 2, 3 * 2), preview.size)
        self.assertEqual((10, 20, 30, 255), preview.getpixel((0, 0)))
        self.assertEqual(GREEN, preview.getpixel((2, 2)))


if __name__ == "__main__":
    unittest.main()
