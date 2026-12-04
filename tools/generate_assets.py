from __future__ import annotations

import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw


ROOT = Path(__file__).resolve().parents[1]
SEED = 81357
random.seed(SEED)

COLORS = {
    "dark": "#35383D",
    "medium": "#60636A",
    "mineral": "#92958F",
    "light": "#B8B8AA",
    "engraving": "#D8D5C5",
    "recess": "#202329",
    "metal": "#828990",
    "glass": "#A2BCC1",
    "matter": "#4DD9D5",
    "rifts": "#B875FF",
    "knowledge": "#FFF1C4",
    "energy": "#F04C4C",
    "life": "#FFD05A",
}


def rgb(value: str) -> tuple[int, int, int]:
    value = value.lstrip("#")
    return tuple(int(value[index:index + 2], 16) for index in (0, 2, 4))


def save_png(image: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, format="PNG")


def mineral_surface(size: int = 16, seed: int = SEED) -> Image.Image:
    rng = random.Random(seed)
    image = Image.new("RGBA", (size, size), rgb(COLORS["mineral"]) + (255,))
    pixels = image.load()
    shades = [COLORS["dark"], COLORS["medium"], COLORS["mineral"], COLORS["light"]]
    for y in range(size):
        for x in range(size):
            base = rng.choice(shades)
            if rng.random() < 0.18:
                pixels[x, y] = rgb(base) + (255,)
    draw = ImageDraw.Draw(image)
    draw.rectangle((0, 0, size - 1, size - 1), outline=rgb(COLORS["dark"]) + (255,))
    draw.line((1, 1, size - 2, 1), fill=rgb(COLORS["light"]) + (255,))
    draw.line((1, size - 2, size - 2, size - 2), fill=rgb(COLORS["medium"]) + (255,))
    return image


def structural_frame(size: int = 16, seed: int = SEED) -> Image.Image:
    image = mineral_surface(size, seed)
    draw = ImageDraw.Draw(image)
    dark = rgb(COLORS["dark"]) + (255,)
    medium = rgb(COLORS["medium"]) + (255,)
    light = rgb(COLORS["light"]) + (255,)
    draw.rectangle((1, 1, size - 2, size - 2), outline=dark, width=1)
    draw.rectangle((3, 3, size - 4, size - 4), outline=medium, width=1)
    draw.line((1, 3, 3, 1), fill=light)
    draw.line((size - 4, size - 2, size - 2, size - 4), fill=dark)
    return image


def recessed_panel(size: int = 16, seed: int = SEED, accent: str | None = None) -> Image.Image:
    image = structural_frame(size, seed)
    draw = ImageDraw.Draw(image)
    recess = rgb(COLORS["recess"]) + (255,)
    draw.rectangle((4, 4, size - 5, size - 5), fill=recess)
    draw.line((5, 4, size - 6, 4), fill=rgb(COLORS["medium"]) + (255,))
    if accent:
        c = rgb(accent) + (255,)
        center = size // 2
        draw.ellipse((center - 3, center - 3, center + 3, center + 3), outline=c)
        draw.point((center, center), fill=c)
    return image


def circular_symbol(accent: str, size: int = 16, mirroring: bool = False) -> Image.Image:
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    c = rgb(accent) + (255,)
    recess = rgb(COLORS["recess"]) + (255,)
    center = size // 2
    draw.ellipse((3, 3, size - 4, size - 4), fill=recess, outline=rgb(COLORS["engraving"]) + (255,))
    draw.ellipse((5, 5, size - 6, size - 6), outline=c)
    draw.line((center, 4, center, size - 5), fill=c)
    draw.line((4, center, size - 5, center), fill=c)
    if mirroring:
        for offset in (-2, 2):
            draw.line((center, center, center + offset, center - 4), fill=c)
            draw.line((center, center, center - offset, center + 4), fill=c)
    else:
        draw.polygon([(center, 5), (size - 5, center), (center, size - 5), (5, center)], outline=c)
    draw.rectangle((center - 1, center - 1, center + 1, center + 1), fill=c)
    return image


def connection_port(size: int = 16, accent: str | None = None) -> Image.Image:
    image = structural_frame(size, 201)
    draw = ImageDraw.Draw(image)
    draw.rectangle((2, 5, size - 3, size - 6), fill=rgb(COLORS["recess"]) + (255,))
    draw.rectangle((4, 6, size - 5, size - 7), outline=rgb(COLORS["metal"]) + (255,))
    if accent:
        draw.rectangle((7, 7, size - 8, size - 8), fill=rgb(accent) + (255,))
    return image


def glass_surface(size: int = 16, seed: int = SEED) -> Image.Image:
    image = Image.new("RGBA", (size, size), rgb(COLORS["glass"]) + (70,))
    draw = ImageDraw.Draw(image)
    dark = rgb(COLORS["dark"]) + (255,)
    draw.rectangle((1, 1, size - 2, size - 2), outline=dark)
    draw.line((3, 3, size - 4, size - 4), fill=(255, 255, 255, 100))
    return image


def glow_accent(image: Image.Image, points: list[tuple[int, int]], accent: str, radius: int = 2) -> None:
    overlay = Image.new("RGBA", image.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)
    c = rgb(accent)
    for x, y in points:
        draw.ellipse((x - radius, y - radius, x + radius, y + radius), fill=c + (110,))
    image.alpha_composite(overlay)


def item_sprite(name: str, painter, size: int = 16) -> None:
    path = ROOT / "tools" / "preview" / f"{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    painter(ImageDraw.Draw(image), size)
    save_png(image, path)


def write_json(path: Path, data: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def block_model(namespace: str, name: str, all_texture: str, textures: dict[str, str] | None = None) -> None:
    if textures is None:
        textures = {"all": all_texture}
        data = {"parent": "minecraft:block/cube_all", "textures": textures}
    else:
        data = {"parent": "minecraft:block/cube", "textures": textures}
    write_json(ROOT / namespace / "src/main/resources/assets" / namespace.split("/")[-1] / "models/block" / f"{name}.json", data)


def item_model(namespace: str, name: str, texture_namespace: str, texture_name: str) -> None:
    data = {
        "model": {
            "type": "minecraft:model",
            "model": f"{texture_namespace}:item/{texture_name}",
        }
    }
    write_json(ROOT / namespace / "src/main/resources/assets" / namespace.split("/")[-1] / "items" / f"{name}.json", data)


def generate_shared_textures() -> dict[str, Path]:
    out: dict[str, Path] = {}
    matter = ROOT / "matter/src/main/resources/assets/arcane_matter/textures"
    core = ROOT / "core/src/main/resources/assets/arcane_core/textures"
    rifts = ROOT / "rifts/src/main/resources/assets/arcane_rifts/textures"
    knowledge = ROOT / "knowledge/src/main/resources/assets/arcane_knowledge/textures"

    textures = {
        ("matter", "block/mineral_casing"): mineral_surface(16, 100),
        ("matter", "block/structural_frame"): structural_frame(16, 101),
        ("matter", "block/recessed_panel"): recessed_panel(16, 102),
        ("matter", "block/connection_port"): connection_port(16),
        ("matter", "block/glass"): glass_surface(16, 103),
        ("core", "block/mineral_casing"): mineral_surface(16, 100),
        ("core", "block/structural_frame"): structural_frame(16, 101),
        ("core", "block/recessed_panel"): recessed_panel(16, 102),
        ("core", "block/connection_port"): connection_port(16),
        ("rifts", "block/rift_mineral"): structural_frame(16, 301),
        ("knowledge", "block/knowledge_mineral"): structural_frame(16, 401),
    }
    for (namespace, relative), image in textures.items():
        base = {"matter": matter, "core": core, "rifts": rifts, "knowledge": knowledge}[namespace]
        path = base / f"{relative}.png"
        save_png(image, path)
        out[f"{namespace}/{relative}"] = path
    return out


def generate_machine_textures() -> list[tuple[str, str, Path]]:
    base = ROOT / "matter/src/main/resources/assets/arcane_matter/textures"
    generated: list[tuple[str, str, Path]] = []

    # Extractor: single circular containment chamber.
    extractor = structural_frame(16, 501)
    draw = ImageDraw.Draw(extractor)
    draw.rectangle((4, 4, 11, 11), fill=rgb(COLORS["recess"]) + (255,), outline=rgb(COLORS["metal"]) + (255,))
    draw.ellipse((5, 5, 10, 10), outline=rgb(COLORS["matter"]) + (255,))
    draw.line((7, 5, 7, 10), fill=rgb(COLORS["matter"]) + (255,))
    draw.line((5, 7, 10, 7), fill=rgb(COLORS["matter"]) + (255,))
    draw.point((8, 8), fill=rgb(COLORS["knowledge"]) + (255,))
    path = base / "block/arcane_extractor.png"
    save_png(extractor, path)
    generated.append(("matter", "arcane_extractor", path))

    # Duplicator: mirrored chambers and a shared transmutation bridge.
    duplicator = structural_frame(16, 502)
    draw = ImageDraw.Draw(duplicator)
    for x in (3, 9):
        draw.rectangle((x, 5, x + 4, 10), fill=rgb(COLORS["recess"]) + (255,), outline=rgb(COLORS["metal"]) + (255,))
        draw.ellipse((x + 1, 6, x + 3, 9), outline=rgb(COLORS["matter"]) + (255,))
    draw.line((7, 7, 9, 7), fill=rgb(COLORS["knowledge"]) + (255,), width=2)
    draw.line((7, 7, 7, 9), fill=rgb(COLORS["matter"]) + (255,))
    draw.point((7, 7), fill=rgb(COLORS["knowledge"]) + (255,))
    path = base / "block/arcane_duplicator.png"
    save_png(duplicator, path)
    generated.append(("matter", "arcane_duplicator", path))

    # Creative generator: pale core with neutral casing.
    generator = structural_frame(16, 601)
    draw = ImageDraw.Draw(generator)
    draw.rectangle((5, 5, 10, 10), fill=rgb(COLORS["recess"]) + (255,))
    draw.ellipse((6, 6, 9, 9), fill=(235, 255, 252, 255), outline=rgb(COLORS["matter"]) + (255,))
    draw.rectangle((7, 7, 8, 8), fill=(255, 255, 255, 255))
    path = ROOT / "core/src/main/resources/assets/arcane_core/textures/block/creative_generator.png"
    save_png(generator, path)
    generated.append(("core", "creative_generator", path))
    return generated


def generate_ritual_textures() -> None:
    base = ROOT / "matter/src/main/resources/assets/arcane_matter/textures/block"
    colors = {
        0: COLORS["mineral"],
        1: "#4A7778",
        2: "#865555",
        3: "#665A7A",
        4: "#887B4E",
        5: COLORS["matter"],
        6: COLORS["energy"],
        7: COLORS["rifts"],
        8: COLORS["life"],
    }
    for state, accent in colors.items():
        image = structural_frame(16, 700 + state)
        draw = ImageDraw.Draw(image)
        draw.rectangle((5, 2, 10, 13), fill=rgb(COLORS["recess"]) + (255,), outline=rgb(COLORS["metal"]) + (255,))
        draw.rectangle((6, 3, 9, 12), outline=rgb(accent) + (255,))
        draw.ellipse((6, 2, 9, 5), fill=rgb(accent) + (255,) if state >= 5 else rgb(accent) + (180,))
        draw.rectangle((7, 13, 8, 14), fill=rgb(accent) + (255,))
        save_png(image, base / f"ritual_pillar_{state}.png")


def generate_portal_texture() -> None:
    base = ROOT / "matter/src/main/resources/assets/arcane_matter/textures/block"
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    draw.polygon([(12, 1), (19, 4), (17, 10), (21, 16), (18, 24), (23, 31),
                  (12, 31), (14, 23), (10, 17), (13, 10)], fill=(8, 8, 14, 255))
    draw.line((11, 1, 14, 10, 10, 17, 13, 24, 11, 31), fill=rgb(COLORS["rifts"]) + (220,), width=2)
    draw.line((20, 3, 17, 10, 21, 16, 18, 24, 23, 31), fill=rgb(COLORS["matter"]) + (160,), width=1)
    for point in [(6, 8), (26, 12), (24, 27), (4, 22)]:
        x, y = point
        draw.polygon([(x, y), (x + 3, y - 2), (x + 5, y + 1), (x + 2, y + 4)], fill=rgb(COLORS["rifts"]) + (180,))
    save_png(image, base / "arcane_portal.png")


def generate_item_textures() -> list[tuple[str, str, Path]]:
    generated: list[tuple[str, str, Path]] = []

    def save_item(namespace: str, category: str, name: str, image: Image.Image) -> None:
        module_roots = {
            "matter": (ROOT / "matter", "arcane_matter"),
            "core": (ROOT / "core", "arcane_core"),
            "rifts": (ROOT / "rifts", "arcane_rifts"),
            "knowledge": (ROOT / "knowledge", "arcane_knowledge"),
        }
        module_root, resource_namespace = module_roots[namespace]
        path = module_root / "src/main/resources/assets" / resource_namespace / "textures" / "item" / f"{name}.png"
        save_png(image, path)
        generated.append((resource_namespace, name, path))
        preview = ROOT / "tools/preview" / f"{resource_namespace}_{name}.png"
        save_png(image.resize((64, 64), Image.Resampling.NEAREST), preview)

    matter_assets = ROOT / "matter/src/main/resources/assets/arcane_matter"
    core_assets = ROOT / "core/src/main/resources/assets/arcane_core"
    rifts_assets = ROOT / "rifts/src/main/resources/assets/arcane_rifts"
    knowledge_assets = ROOT / "knowledge/src/main/resources/assets/arcane_knowledge"

    essence = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(essence)
    draw.polygon([(4, 2), (10, 2), (13, 6), (11, 12), (7, 14), (3, 10), (5, 7)], fill=rgb(COLORS["matter"]) + (220,))
    draw.polygon([(6, 5), (9, 4), (11, 7), (9, 11), (6, 10), (5, 7)], fill=rgb(COLORS["knowledge"]) + (255,))
    draw.rectangle((7, 7, 8, 8), fill=(255, 255, 255, 255))
    save_item("matter", "item", "arcane_essence", essence)

    for name, confined in (("empty_vessel", False), ("confined_portal", True)):
        vessel = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        draw = ImageDraw.Draw(vessel)
        draw.polygon([(5, 2), (10, 2), (10, 5), (12, 7), (12, 12), (10, 14), (5, 14), (3, 12), (3, 7), (5, 5)], fill=rgb(COLORS["glass"]) + (150,), outline=rgb(COLORS["metal"]) + (255,))
        draw.rectangle((5, 2, 10, 4), fill=rgb(COLORS["metal"]) + (255,))
        draw.rectangle((6, 3, 9, 5), fill=rgb(COLORS["dark"]) + (255,))
        draw.polygon([(6, 7), (8, 6), (10, 8), (9, 11), (7, 12), (5, 10)], outline=rgb(COLORS["engraving"]) + (255,))
        if confined:
            draw.polygon([(7, 6), (9, 8), (8, 10), (10, 12), (6, 12), (7, 9)], fill=rgb(COLORS["rifts"]) + (220,))
            draw.rectangle((7, 8, 8, 9), fill=(255, 255, 255, 255))
        save_item("matter", "item", name, vessel)

    locator = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(locator)
    draw.polygon([(2, 8), (8, 2), (14, 8), (8, 14)], fill=rgb(COLORS["medium"]) + (255,), outline=rgb(COLORS["dark"]) + (255,))
    draw.ellipse((5, 5, 10, 10), fill=rgb(COLORS["recess"]) + (255,), outline=rgb(COLORS["engraving"]) + (255,))
    draw.line((8, 7, 11, 4), fill=rgb(COLORS["matter"]) + (255,), width=2)
    draw.rectangle((7, 7, 8, 8), fill=(255, 255, 255, 255))
    save_item("matter", "item", "arcane_locator", locator)

    goggles = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(goggles)
    draw.line((1, 7, 15, 7), fill=rgb(COLORS["dark"]) + (255,), width=2)
    for left in (2, 9):
        draw.rectangle((left, 5, left + 5, 10), fill=rgb(COLORS["metal"]) + (255,), outline=rgb(COLORS["dark"]) + (255,))
        draw.rectangle((left + 1, 6, left + 4, 9), fill=rgb(COLORS["glass"]) + (220,))
        draw.point((left + 2, 7), fill=rgb(COLORS["matter"]) + (255,))
    save_item("core", "item", "arcane_goggles", goggles)

    orb = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(orb)
    draw.ellipse((3, 3, 12, 12), fill=rgb(COLORS["recess"]) + (255,), outline=rgb(COLORS["rifts"]) + (255,))
    draw.arc((5, 4, 12, 10), 30, 250, fill=rgb(COLORS["knowledge"]) + (255,))
    draw.line((7, 5, 9, 10), fill=rgb(COLORS["matter"]) + (255,))
    save_item("rifts", "item", "arcane_orb", orb)

    grimoire = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(grimoire)
    draw.rectangle((3, 2, 12, 13), fill=rgb(COLORS["dark"]) + (255,), outline=rgb(COLORS["metal"]) + (255,))
    draw.line((8, 3, 8, 12), fill=rgb(COLORS["engraving"]) + (255,))
    draw.ellipse((5, 5, 11, 11), outline=rgb(COLORS["knowledge"]) + (255,))
    draw.line((8, 5, 8, 11), fill=rgb(COLORS["knowledge"]) + (255,))
    draw.line((5, 8, 11, 8), fill=rgb(COLORS["knowledge"]) + (255,))
    save_item("knowledge", "item", "grimoire", grimoire)

    return generated


def generate_models_and_blockstates() -> None:
    matter_root = ROOT / "matter"
    core_root = ROOT / "core"
    rifts_root = ROOT / "rifts"
    knowledge_root = ROOT / "knowledge"

    for ns_root, namespace in ((matter_root, "arcane_matter"), (core_root, "arcane_core"), (rifts_root, "arcane_rifts"), (knowledge_root, "arcane_knowledge")):
        (ns_root / "src/main/resources/assets" / namespace / "textures/block").mkdir(parents=True, exist_ok=True)
        (ns_root / "src/main/resources/assets" / namespace / "textures/item").mkdir(parents=True, exist_ok=True)
        (ns_root / "src/main/resources/assets" / namespace / "models/block").mkdir(parents=True, exist_ok=True)
        (ns_root / "src/main/resources/assets" / namespace / "models/item").mkdir(parents=True, exist_ok=True)

    # Block models use only native cube geometry.
    write_json(matter_root / "src/main/resources/assets/arcane_matter/models/block/arcane_extractor.json", {
        "parent": "minecraft:block/cube",
        "textures": {
            "particle": "arcane_matter:block/structural_frame",
            "down": "arcane_matter:block/mineral_casing",
            "up": "arcane_matter:block/arcane_extractor",
            "north": "arcane_matter:block/connection_port",
            "south": "arcane_matter:block/arcane_extractor",
            "east": "arcane_matter:block/connection_port",
            "west": "arcane_matter:block/connection_port",
        },
    })
    write_json(matter_root / "src/main/resources/assets/arcane_matter/models/block/arcane_duplicator.json", {
        "parent": "minecraft:block/cube",
        "textures": {
            "particle": "arcane_matter:block/structural_frame",
            "down": "arcane_matter:block/mineral_casing",
            "up": "arcane_matter:block/arcane_duplicator",
            "north": "arcane_matter:block/connection_port",
            "south": "arcane_matter:block/arcane_duplicator",
            "east": "arcane_matter:block/connection_port",
            "west": "arcane_matter:block/connection_port",
        },
    })
    write_json(core_root / "src/main/resources/assets/arcane_core/models/block/creative_generator.json", {
        "parent": "minecraft:block/cube",
        "textures": {
            "particle": "arcane_core:block/structural_frame",
            "down": "arcane_core:block/mineral_casing",
            "up": "arcane_core:block/creative_generator",
            "north": "arcane_core:block/connection_port",
            "south": "arcane_core:block/creative_generator",
            "east": "arcane_core:block/connection_port",
            "west": "arcane_core:block/connection_port",
        },
    })

    for state in range(9):
        write_json(matter_root / "src/main/resources/assets/arcane_matter/models/block" / f"ritual_pillar_{state}.json", {
            "parent": "minecraft:block/cube",
            "textures": {
                "particle": "arcane_matter:block/structural_frame",
                "down": "arcane_matter:block/mineral_casing",
                "up": f"arcane_matter:block/ritual_pillar_{state}",
                "north": f"arcane_matter:block/ritual_pillar_{state}",
                "south": f"arcane_matter:block/ritual_pillar_{state}",
                "east": f"arcane_matter:block/ritual_pillar_{state}",
                "west": f"arcane_matter:block/ritual_pillar_{state}",
            },
        })

    write_json(matter_root / "src/main/resources/assets/arcane_matter/models/block/arcane_portal.json", {
        "parent": "minecraft:block/block",
        "ambientocclusion": False,
        "textures": {
            "particle": "arcane_matter:block/arcane_portal",
            "portal": "arcane_matter:block/arcane_portal"
        },
        "elements": [
            {
                "from": [
                    0,
                    0,
                    8
                ],
                "to": [
                    16,
                    16,
                    8
                ],
                "shade": False,
                "faces": {
                    "north": {
                        "texture": "#portal",
                        "uv": [
                            0,
                            0,
                            16,
                            16
                        ]
                    },
                    "south": {
                        "texture": "#portal",
                        "uv": [
                            0,
                            0,
                            16,
                            16
                        ]
                    }
                }
            },
            {
                "from": [
                    8,
                    0,
                    0
                ],
                "to": [
                    8,
                    16,
                    16
                ],
                "shade": False,
                "faces": {
                    "east": {
                        "texture": "#portal",
                        "uv": [
                            0,
                            0,
                            16,
                            16
                        ]
                    },
                    "west": {
                        "texture": "#portal",
                        "uv": [
                            0,
                            0,
                            16,
                            16
                        ]
                    }
                }
            }
        ]
    })

    write_json(rifts_root / "src/main/resources/assets/arcane_rifts/models/block/dimensional_rift.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": "arcane_rifts:block/rift_mineral"},
    })
    write_json(knowledge_root / "src/main/resources/assets/arcane_knowledge/models/block/knowledge_monolith.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": "arcane_knowledge:block/knowledge_mineral"},
    })

    # Preserve every existing blockstate property exactly.
    write_json(matter_root / "src/main/resources/assets/arcane_matter/blockstates/arcane_extractor.json",
               {"variants": {"": {"model": "arcane_matter:block/arcane_extractor"}}})
    write_json(matter_root / "src/main/resources/assets/arcane_matter/blockstates/arcane_duplicator.json",
               {"variants": {"": {"model": "arcane_matter:block/arcane_duplicator"}}})
    write_json(core_root / "src/main/resources/assets/arcane_core/blockstates/creative_generator.json",
               {"variants": {"": {"model": "arcane_core:block/creative_generator"}}})
    write_json(rifts_root / "src/main/resources/assets/arcane_rifts/blockstates/dimensional_rift.json",
               {"variants": {"": {"model": "arcane_rifts:block/dimensional_rift"}}})
    write_json(knowledge_root / "src/main/resources/assets/arcane_knowledge/blockstates/knowledge_monolith.json",
               {"variants": {"": {"model": "arcane_knowledge:block/knowledge_monolith"}}})

    pillar_variants = {f"color={state}": {"model": f"arcane_matter:block/ritual_pillar_{state}"} for state in range(9)}
    write_json(matter_root / "src/main/resources/assets/arcane_matter/blockstates/ritual_pillar.json", {"variants": pillar_variants})

    portal_variants = {"": {"model": "arcane_matter:block/arcane_portal"}}
    write_json(matter_root / "src/main/resources/assets/arcane_matter/blockstates/arcane_portal.json", {"variants": portal_variants})

    # Item definitions point to dedicated 16x16 sprites/models.
    item_names = {
        "matter": ["arcane_extractor", "arcane_duplicator", "ritual_pillar", "arcane_essence", "empty_vessel", "confined_portal", "arcane_locator"],
        "core": ["creative_generator", "arcane_goggles"],
        "rifts": ["dimensional_rift", "arcane_orb"],
        "knowledge": ["knowledge_monolith", "grimoire"],
    }
    roots = {"matter": matter_root, "core": core_root, "rifts": rifts_root, "knowledge": knowledge_root}
    namespaces = {"matter": "arcane_matter", "core": "arcane_core", "rifts": "arcane_rifts", "knowledge": "arcane_knowledge"}
    for module, names in item_names.items():
        root = roots[module]
        namespace = namespaces[module]
        for name in names:
            if name == "ritual_pillar":
                model = "arcane_matter:block/ritual_pillar_0"
            elif name in ("arcane_extractor", "arcane_duplicator", "creative_generator"):
                model = f"{namespace}:block/{name}"
            elif name == "dimensional_rift":
                model = "arcane_rifts:block/dimensional_rift"
            elif name == "knowledge_monolith":
                model = "arcane_knowledge:block/knowledge_monolith"
            else:
                model = f"{namespace}:item/{name}"
                write_json(root / "src/main/resources/assets" / namespace / "models/item" / f"{name}.json", {
                    "parent": "minecraft:item/generated",
                    "textures": {"layer0": f"{namespace}:item/{name}"},
                })
            write_json(root / "src/main/resources/assets" / namespace / "items" / f"{name}.json", {
                "model": {"type": "minecraft:model", "model": model}
            })


def generate_preview() -> None:
    previews = sorted((ROOT / "tools/preview").glob("*_*.png"))
    previews += sorted(ROOT.glob("*/src/main/resources/assets/*/textures/**/*.png"))
    unique = []
    seen = set()
    for path in previews:
        if path not in seen:
            seen.add(path)
            unique.append(path)
    if not unique:
        return
    cols = 5
    rows = math.ceil(len(unique) / cols)
    sheet = Image.new("RGBA", (cols * 80, rows * 80), rgb(COLORS["dark"]) + (255,))
    draw = ImageDraw.Draw(sheet)
    for index, path in enumerate(unique):
        x = (index % cols) * 80
        y = (index // cols) * 80
        image = Image.open(path).convert("RGBA")
        image = image.resize((64, 64), Image.Resampling.NEAREST)
        sheet.alpha_composite(image, (x + 8, y + 4))
        draw.text((x + 4, y + 68), path.stem[:14], fill=rgb(COLORS["engraving"]) + (255,))
    save_png(sheet, ROOT / "tools/preview/contact_sheet.png")


def main() -> None:
    generate_shared_textures()
    generate_machine_textures()
    generate_ritual_textures()
    generate_portal_texture()
    generate_item_textures()
    generate_models_and_blockstates()
    generate_preview()
    print("Generated Arcane Domination graphical resources.")


if __name__ == "__main__":
    main()
