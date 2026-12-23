"""Pixel-art toolkit for Labyrinth PD.

Sprites are written as text specs (one character per pixel), rendered to PNG
sheets, checked, and previewed next to Shattered's own art. Run
`python px.py --help` for the commands.
"""

import argparse
import sys
from dataclasses import dataclass
from pathlib import Path

from PIL import Image, ImageDraw

CLEAR = (0, 0, 0, 0)
DEFAULT_BACKGROUND = "#4a463e"
SYMBOLS = (
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    "@$%&*+=?!<>^~/|"
)
DARK_LUMINANCE = 64
NEIGHBOURS_4 = ((1, 0), (-1, 0), (0, 1), (0, -1))
NEIGHBOURS_8 = NEIGHBOURS_4 + ((1, 1), (1, -1), (-1, 1), (-1, -1))


class SpecError(ValueError):
    pass


@dataclass(frozen=True)
class Spec:
    width: int
    height: int
    palette: dict
    frames: tuple


def parse_colour(text):
    value = text.strip().lower()
    if value in ("transparent", "clear", "none"):
        return CLEAR
    digits = value.lstrip("#")
    if len(digits) not in (6, 8) or any(c not in "0123456789abcdef" for c in digits):
        raise SpecError(f"not a colour: {text!r} (use #rrggbb, #rrggbbaa or transparent)")
    channels = tuple(int(digits[i:i + 2], 16) for i in range(0, len(digits), 2))
    return channels if len(channels) == 4 else channels + (255,)


def colour_hex(colour):
    r, g, b, a = colour
    return f"#{r:02x}{g:02x}{b:02x}" + ("" if a == 255 else f"{a:02x}")


def luminance(colour):
    r, g, b = colour[:3]
    return 0.299 * r + 0.587 * g + 0.114 * b


def parse_spec(text):
    width = height = None
    palette = {}
    frames = []
    section = None
    for number, raw in enumerate(text.splitlines(), start=1):
        line = raw.rstrip()
        if not line.strip() or line.lstrip().startswith(";"):
            continue
        words = line.split()
        if words[0] == "size" and len(words) == 3:
            width, height = int(words[1]), int(words[2])
            section = None
        elif line.strip() == "palette":
            section = "palette"
        elif words[0] == "frame":
            if width is None:
                raise SpecError(f"line {number}: 'size W H' must come before frames")
            frames.append((" ".join(words[1:]) or f"frame{len(frames)}", []))
            section = "frame"
        elif section == "palette":
            symbol, _, value = line.strip().partition(" ")
            if len(symbol) != 1:
                raise SpecError(f"line {number}: palette symbol must be one character: {symbol!r}")
            palette[symbol] = parse_colour(value)
        elif section == "frame":
            _add_row(frames[-1], line.strip(), width, height, palette, number)
        else:
            raise SpecError(f"line {number}: unexpected text {line!r}")
    if width is None:
        raise SpecError("missing 'size W H'")
    for name, rows in frames:
        if len(rows) != height:
            raise SpecError(f"frame {name!r} has {len(rows)} rows, expected {height}")
    return Spec(width, height, dict(palette), tuple((name, tuple(rows)) for name, rows in frames))


def _add_row(frame, row, width, height, palette, number):
    name, rows = frame
    if len(row) != width:
        raise SpecError(f"line {number}: frame {name!r} row {len(rows)} is {len(row)} wide, expected {width}")
    if len(rows) >= height:
        raise SpecError(f"line {number}: frame {name!r} has more than {height} rows")
    for column, symbol in enumerate(row):
        if symbol not in palette:
            raise SpecError(
                f"line {number}: frame {name!r} row {len(rows)} column {column}: "
                f"symbol {symbol!r} is not in the palette")
    rows.append(row)


def render_spec(spec, columns=None):
    count = len(spec.frames)
    columns = columns or max(count, 1)
    rows_of_frames = (count + columns - 1) // columns if count else 1
    sheet = Image.new("RGBA", (spec.width * columns, spec.height * rows_of_frames), CLEAR)
    for index, (_, rows) in enumerate(spec.frames):
        left = (index % columns) * spec.width
        top = (index // columns) * spec.height
        for y, row in enumerate(rows):
            for x, symbol in enumerate(row):
                sheet.putpixel((left + x, top + y), spec.palette[symbol])
    return sheet


@dataclass(frozen=True)
class Layout:
    tile_width: int
    tile_height: int
    atlases: dict
    legend: dict
    layers: tuple


def parse_layout(text):
    tile_width = tile_height = None
    atlases = {}
    legend = {}
    layers = []
    section = None
    for number, raw in enumerate(text.splitlines(), start=1):
        line = raw.strip()
        if not line or line.startswith(";"):
            continue
        words = line.split()
        if words[0] == "tile" and len(words) in (2, 3):
            tile_width, tile_height = int(words[1]), int(words[-1])
            section = None
        elif words[0] == "atlas" and len(words) == 3:
            atlases[words[1]] = words[2]
            section = None
        elif line == "legend":
            section = "legend"
        elif words[0] == "layer" and len(words) == 2:
            layers.append((words[1], []))
            section = "layer"
        elif section == "legend":
            if len(words) != 2 or len(words[0]) != 1:
                raise SpecError(f"line {number}: legend lines are 'CHAR atlas:frame' or 'CHAR none'")
            if words[1] == "none":
                legend[words[0]] = None
            else:
                atlas, _, frame = words[1].partition(":")
                legend[words[0]] = (atlas, frame)
        elif section == "layer":
            for column, symbol in enumerate(line):
                if symbol not in legend:
                    raise SpecError(
                        f"line {number}: layer {layers[-1][0]!r} column {column}: "
                        f"{symbol!r} is not in the legend")
            layers[-1][1].append(line)
        else:
            raise SpecError(f"line {number}: unexpected text {line!r}")
    if tile_width is None:
        raise SpecError("missing 'tile W H'")
    widths = {len(row) for _, rows in layers for row in rows}
    heights = {len(rows) for _, rows in layers}
    if len(widths) > 1 or len(heights) > 1:
        raise SpecError(f"layers must share one size; found widths {sorted(widths)} and heights {sorted(heights)}")
    return Layout(tile_width, tile_height, dict(atlases), dict(legend),
                  tuple((name, tuple(rows)) for name, rows in layers))


def frame_image(spec, name):
    for frame_name, rows in spec.frames:
        if frame_name == name:
            return render_spec(Spec(spec.width, spec.height, spec.palette, ((frame_name, rows),)))
    raise SpecError(f"no frame named {name!r}")


def compose(layout, atlases, layers=None):
    rows_count = len(layout.layers[0][1]) if layout.layers else 0
    columns = len(layout.layers[0][1][0]) if rows_count else 0
    canvas = Image.new("RGBA", (columns * layout.tile_width, rows_count * layout.tile_height), CLEAR)
    cache = {}
    for layer_name, rows in layout.layers:
        if layers is not None and layer_name not in layers:
            continue
        for y, row in enumerate(rows):
            for x, symbol in enumerate(row):
                entry = layout.legend[symbol]
                if entry is None:
                    continue
                if entry not in cache:
                    atlas, frame = entry
                    if atlas not in atlases:
                        raise SpecError(f"legend {symbol!r} uses unknown atlas {atlas!r}")
                    cache[entry] = frame_image(atlases[atlas], frame)
                left, top = x * layout.tile_width, y * layout.tile_height
                piece = cache[entry]
                fit = piece.crop((0, 0, min(piece.width, canvas.width - left), min(piece.height, canvas.height - top)))
                canvas.alpha_composite(fit, (left, top))
    return canvas


def frame_boxes(image, cell_width, cell_height):
    return [
        (left, top, left + cell_width, top + cell_height)
        for top in range(0, image.height - cell_height + 1, cell_height)
        for left in range(0, image.width - cell_width + 1, cell_width)
    ]


def _pixels(image):
    flattened = getattr(image, "get_flattened_data", None)
    return flattened() if flattened else image.getdata()


def _normalised(pixel):
    return CLEAR if pixel[3] == 0 else pixel


def dump_image(image, cell_width, cell_height, frames=None):
    image = image.convert("RGBA")
    boxes = frame_boxes(image, cell_width, cell_height)
    chosen = list(range(len(boxes))) if frames is None else list(frames)
    crops = [(index, image.crop(boxes[index])) for index in chosen]

    counts = {}
    for _, crop in crops:
        for pixel in _pixels(crop):
            pixel = _normalised(pixel)
            if pixel != CLEAR:
                counts[pixel] = counts.get(pixel, 0) + 1
    ordered = sorted(counts, key=lambda colour: (-counts[colour], colour))
    if len(ordered) > len(SYMBOLS):
        raise SpecError(f"{len(ordered)} colours is more than the {len(SYMBOLS)} symbols available; quantize first")
    symbol_of = {CLEAR: "."}
    symbol_of.update({colour: SYMBOLS[i] for i, colour in enumerate(ordered)})

    lines = [f"size {cell_width} {cell_height}", "palette", ". transparent"]
    lines += [f"{symbol_of[colour]} {colour_hex(colour)}" for colour in ordered]
    for index, crop in crops:
        lines.append(f"frame f{index}")
        pixels = [_normalised(pixel) for pixel in _pixels(crop)]
        for y in range(cell_height):
            row = pixels[y * cell_width:(y + 1) * cell_width]
            lines.append("".join(symbol_of[pixel] for pixel in row))
    return "\n".join(lines) + "\n"


def extract_palette(image):
    counts = {}
    for pixel in _pixels(image.convert("RGBA")):
        if pixel[3] == 255:
            counts[pixel] = counts.get(pixel, 0) + 1
    return sorted(counts, key=lambda colour: (-counts[colour], colour))


def _distance(a, b):
    return sum((a[i] - b[i]) ** 2 for i in range(3)) ** 0.5


def quantize_to(image, palette):
    image = image.convert("RGBA")
    result = Image.new("RGBA", image.size, CLEAR)
    nearest = {}
    for y in range(image.height):
        for x in range(image.width):
            pixel = image.getpixel((x, y))
            if pixel[3] < 128:
                continue
            if pixel not in nearest:
                nearest[pixel] = min(palette, key=lambda colour: _distance(pixel, colour))
            result.putpixel((x, y), nearest[pixel])
    return result


def near_duplicates(image, threshold=8):
    colours = sorted({pixel for pixel in _pixels(image.convert("RGBA")) if pixel[3] == 255})
    return [
        (first, second)
        for index, first in enumerate(colours)
        for second in colours[index + 1:]
        if _distance(first, second) <= threshold
    ]


def diff_count(before, after):
    before, after = before.convert("RGBA"), after.convert("RGBA")
    if before.size != after.size:
        raise ValueError(f"sizes differ: {before.size} and {after.size}")
    return sum(
        1 for old, new in zip(_pixels(before), _pixels(after))
        if _normalised(old) != _normalised(new)
    )


def silhouette(image, colour=(20, 20, 24, 255)):
    image = image.convert("RGBA")
    shape = Image.new("RGBA", image.size, CLEAR)
    for y in range(image.height):
        for x in range(image.width):
            if image.getpixel((x, y))[3] > 0:
                shape.putpixel((x, y), colour)
    return shape


def _opaque(crop, x, y):
    return 0 <= x < crop.width and 0 <= y < crop.height and crop.getpixel((x, y))[3] > 0


def frame_stats(image, cell_width, cell_height):
    image = image.convert("RGBA")
    stats = []
    for index, box in enumerate(frame_boxes(image, cell_width, cell_height)):
        crop = image.crop(box)
        counts = {}
        for pixel in _pixels(crop):
            if pixel[3] > 0:
                counts[pixel] = counts.get(pixel, 0) + 1
        colours = set(counts)
        total = sum(counts.values())
        edge = dark_edge = 0
        for y in range(crop.height):
            for x in range(crop.width):
                if not _opaque(crop, x, y):
                    continue
                if any(not _opaque(crop, x + dx, y + dy) for dx, dy in NEIGHBOURS_4):
                    edge += 1
                    if luminance(crop.getpixel((x, y))) < DARK_LUMINANCE:
                        dark_edge += 1
        stats.append({
            "frame": index,
            "bbox": crop.getbbox(),
            "colours": len(colours),
            "dark_edge_share": round(dark_edge / edge, 2) if edge else 0.0,
            "top_colour_share": round(max(counts.values()) / total, 2) if total else 0.0,
        })
    return stats


ITEM_OUTLINE_MAX_RGB = 32  # Shattered's item outline is black at partial alpha (#00000066)


def is_item_art(path):
    """Item and icon art (under art/items/) may use Shattered's half-transparent outline."""
    parts = [part.lower() for part in Path(str(path).replace("\\", "/")).parts]
    return any(a == "art" and b == "items" for a, b in zip(parts, parts[1:]))


def _is_item_outline(image, x, y):
    """A near-black, half-transparent pixel that touches clear space (diagonals count) or the image border."""
    r, g, b, a = image.getpixel((x, y))
    if not (0 < a < 255) or max(r, g, b) > ITEM_OUTLINE_MAX_RGB:
        return False
    for dx, dy in NEIGHBOURS_8:
        nx, ny = x + dx, y + dy
        if not (0 <= nx < image.width and 0 <= ny < image.height) or image.getpixel((nx, ny))[3] == 0:
            return True
    return False


def lint(image, cell_width, cell_height, max_colours=None, palette=None, tolerance=0, near_duplicate=None,
         item_outline=False):
    image = image.convert("RGBA")
    findings = []
    if near_duplicate is not None:
        for first, second in near_duplicates(image, near_duplicate):
            findings.append(f"near-duplicate colours {colour_hex(first)} and {colour_hex(second)}")
    half = sum(1 for y in range(image.height) for x in range(image.width)
               if 0 < image.getpixel((x, y))[3] < 255 and not (item_outline and _is_item_outline(image, x, y)))
    if half:
        findings.append(f"{half} half-transparent pixels (sprites should be fully opaque or fully clear)")
    for index, box in enumerate(frame_boxes(image, cell_width, cell_height)):
        crop = image.crop(box)
        colours = {pixel for pixel in _pixels(crop) if pixel[3] > 0}
        if max_colours is not None and len(colours) > max_colours:
            findings.append(f"frame {index} uses {len(colours)} colours, limit {max_colours}")
        if palette is not None:
            for colour in sorted(colours):
                if min(_distance(colour, known) for known in palette) > tolerance:
                    findings.append(f"frame {index}: colour {colour_hex(colour)} is not in the reference palette")
        for y in range(crop.height):
            for x in range(crop.width):
                if _opaque(crop, x, y) and not any(_opaque(crop, x + dx, y + dy) for dx, dy in NEIGHBOURS_8):
                    findings.append(f"frame {index}: stray pixel at ({x}, {y})")
    return findings


def preview(images, scale=12, background=None, gap=4):
    background = background or parse_colour(DEFAULT_BACKGROUND)
    width = sum(image.width for image in images) + gap * (len(images) - 1)
    height = max(image.height for image in images)
    canvas = Image.new("RGBA", (width, height), background)
    left = 0
    for image in images:
        canvas.alpha_composite(image.convert("RGBA"), (left, 0))
        left += image.width + gap
    return canvas.resize((width * scale, height * scale), Image.NEAREST)


def numbered_sheet(image, cell_width, cell_height, scale=8, background=None):
    background = background or parse_colour(DEFAULT_BACKGROUND)
    canvas = Image.new("RGBA", image.size, background)
    canvas.alpha_composite(image.convert("RGBA"))
    canvas = canvas.resize((image.width * scale, image.height * scale), Image.NEAREST)
    draw = ImageDraw.Draw(canvas)
    for index, (left, top, right, bottom) in enumerate(frame_boxes(image, cell_width, cell_height)):
        draw.rectangle((left * scale, top * scale, right * scale - 1, bottom * scale - 1), outline=(255, 255, 255, 70))
        draw.text((left * scale + 2, top * scale + 1), str(index), fill=(255, 255, 0, 255))
    return canvas


def animation_frames(image, cell_width, cell_height, indices, scale=12, background=None):
    background = background or parse_colour(DEFAULT_BACKGROUND)
    boxes = frame_boxes(image.convert("RGBA"), cell_width, cell_height)
    frames = []
    for index in indices:
        canvas = Image.new("RGBA", (cell_width, cell_height), background)
        canvas.alpha_composite(image.convert("RGBA").crop(boxes[index]))
        frames.append(canvas.resize((cell_width * scale, cell_height * scale), Image.NEAREST).convert("RGB"))
    return frames


def paste_into(target, source, left, top):
    result = target.convert("RGBA").copy()
    result.paste(source.convert("RGBA"), (left, top))
    return result


def _open(path):
    return Image.open(path).convert("RGBA")


def _cell(args):
    return args.cell[0], args.cell[1]


def _palette_from(path):
    if path is None:
        return None
    if Path(path).suffix.lower() == ".png":
        return extract_palette(_open(path))
    return [parse_colour(line) for line in Path(path).read_text().split() if line.strip()]


def _int_list(text):
    return [int(part) for part in text.split(",") if part != ""]


def _build_parser():
    parser = argparse.ArgumentParser(description="Pixel-art toolkit for Labyrinth PD")
    commands = parser.add_subparsers(dest="command", required=True)

    def add(name, help_text):
        return commands.add_parser(name, help=help_text)

    def cell(sub):
        sub.add_argument("--cell", nargs=2, type=int, default=[16, 16], metavar=("W", "H"), help="frame size, default 16 16")

    sub = add("render", "text spec to PNG sheet")
    sub.add_argument("spec")
    sub.add_argument("out")
    sub.add_argument("--columns", type=int)

    sub = add("dump", "PNG sheet to text spec")
    sub.add_argument("image")
    sub.add_argument("--frames", type=_int_list, help="comma-separated frame indices")
    sub.add_argument("--out")
    cell(sub)

    sub = add("lint", "check a sheet (PNG or .px spec) for common mistakes")
    sub.add_argument("image")
    sub.add_argument("--max-colours", type=int)
    sub.add_argument("--palette", help="PNG or text file of allowed colours")
    sub.add_argument("--tolerance", type=float, default=0)
    sub.add_argument("--near-duplicate", type=float, help="report colour pairs closer than this distance")
    sub.add_argument("--item-outline", action="store_true",
                     help="allow a half-transparent black outline (automatic for files under art/items/)")
    cell(sub)

    sub = add("diff", "count the pixels that differ between two images")
    sub.add_argument("before")
    sub.add_argument("after")

    sub = add("silhouette", "enlarged single-colour shape, to judge readability")
    sub.add_argument("image")
    sub.add_argument("--out", required=True)
    sub.add_argument("--scale", type=int, default=12)
    sub.add_argument("--bg", default="#d8d4c8")

    sub = add("stats", "bounding box, colour count and outline darkness per frame")
    sub.add_argument("image")
    cell(sub)

    sub = add("palette", "list a sheet's colours, most used first")
    sub.add_argument("image")

    sub = add("quantize", "move every pixel to the nearest colour of a reference")
    sub.add_argument("image")
    sub.add_argument("palette", help="PNG or text file of colours")
    sub.add_argument("out")

    sub = add("preview", "enlarge images side by side on a background")
    sub.add_argument("images", nargs="+")
    sub.add_argument("--out", required=True)
    sub.add_argument("--scale", type=int, default=12)
    sub.add_argument("--bg", default=DEFAULT_BACKGROUND)
    sub.add_argument("--gap", type=int, default=4)
    sub.add_argument("--crop", nargs=4, type=int, metavar=("L", "T", "R", "B"), help="crop every image first")

    sub = add("frames", "enlarged sheet with frame numbers")
    sub.add_argument("image")
    sub.add_argument("--out", required=True)
    sub.add_argument("--scale", type=int, default=8)
    sub.add_argument("--bg", default=DEFAULT_BACKGROUND)
    cell(sub)

    sub = add("gif", "animated preview of chosen frames")
    sub.add_argument("image")
    sub.add_argument("--frames", type=_int_list, required=True)
    sub.add_argument("--out", required=True)
    sub.add_argument("--scale", type=int, default=12)
    sub.add_argument("--ms", type=int, default=150, help="milliseconds per frame")
    sub.add_argument("--bg", default=DEFAULT_BACKGROUND)
    cell(sub)

    sub = add("compose", "build a scene from a tile layout and its atlases")
    sub.add_argument("layout")
    sub.add_argument("--out", required=True)
    sub.add_argument("--layers", help="comma-separated layer names, default all")
    sub.add_argument("--scale", type=int, default=1)
    sub.add_argument("--bg", help="background colour; default keeps transparency")

    sub = add("paste", "copy one image into another at a position")
    sub.add_argument("target")
    sub.add_argument("source")
    sub.add_argument("--at", nargs=2, type=int, required=True, metavar=("X", "Y"))
    sub.add_argument("--out", required=True)
    return parser


def main(argv=None):
    args = _build_parser().parse_args(argv)
    command = args.command
    if command == "render":
        render_spec(parse_spec(Path(args.spec).read_text()), args.columns).save(args.out)
    elif command == "dump":
        text = dump_image(_open(args.image), *_cell(args), frames=args.frames)
        if args.out:
            Path(args.out).write_text(text)
        else:
            sys.stdout.write(text)
    elif command == "lint":
        image = (render_spec(parse_spec(Path(args.image).read_text()))
                 if args.image.endswith(".px") else _open(args.image))
        findings = lint(
            image, *_cell(args), args.max_colours, _palette_from(args.palette),
            args.tolerance, args.near_duplicate, item_outline=args.item_outline or is_item_art(args.image))
        sys.stdout.write("\n".join(findings) + "\n" if findings else "clean\n")
        return 1 if findings else 0
    elif command == "diff":
        sys.stdout.write(f"{diff_count(_open(args.before), _open(args.after))} pixels differ\n")
    elif command == "silhouette":
        preview([silhouette(_open(args.image))], args.scale, parse_colour(args.bg)).save(args.out)
    elif command == "stats":
        for row in frame_stats(_open(args.image), *_cell(args)):
            if row["bbox"] is not None:
                sys.stdout.write(f"frame {row['frame']}: bbox {row['bbox']} colours {row['colours']} dark edge {row['dark_edge_share']} top colour {row['top_colour_share']}\n")
    elif command == "palette":
        for colour in extract_palette(_open(args.image)):
            sys.stdout.write(colour_hex(colour) + "\n")
    elif command == "quantize":
        quantize_to(_open(args.image), _palette_from(args.palette)).save(args.out)
    elif command == "preview":
        images = [_open(path) for path in args.images]
        if args.crop:
            images = [image.crop(tuple(args.crop)) for image in images]
        preview(images, args.scale, parse_colour(args.bg), args.gap).save(args.out)
    elif command == "frames":
        numbered_sheet(_open(args.image), *_cell(args), args.scale, parse_colour(args.bg)).save(args.out)
    elif command == "gif":
        frames = animation_frames(_open(args.image), *_cell(args), args.frames, args.scale, parse_colour(args.bg))
        frames[0].save(args.out, save_all=True, append_images=frames[1:], duration=args.ms, loop=0)
    elif command == "compose":
        layout = parse_layout(Path(args.layout).read_text())
        atlases = {name: parse_spec(Path(path).read_text()) for name, path in layout.atlases.items()}
        scene = compose(layout, atlases, args.layers.split(",") if args.layers else None)
        if args.bg:
            backdrop = Image.new("RGBA", scene.size, parse_colour(args.bg))
            backdrop.alpha_composite(scene)
            scene = backdrop
        if args.scale != 1:
            scene = scene.resize((scene.width * args.scale, scene.height * args.scale), Image.NEAREST)
        scene.save(args.out)
    elif command == "paste":
        paste_into(_open(args.target), _open(args.source), args.at[0], args.at[1]).save(args.out)
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except SpecError as error:
        sys.stderr.write(f"spec error: {error}\n")
        sys.exit(2)
