#!/usr/bin/env python3
"""Validate the production mod JAR against one target-matrix entry.

Checks identity, loader metadata, entry points, class-file version and, above all, that the JAR carries nothing that
is not ours: no classes of another loader, of the game, of a test, and no class, asset or jar of Advanced Stands,
Curios or Architectury.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import zipfile
from pathlib import Path

PACKAGE = "com/radaeli/universalarmorstandsswap"
ACCESS_FILE = "universal_armor_stands_swap.accesswidener"

# Mods we integrate with without ever shipping a byte of them (Advanced Stands is all-rights-reserved). These are the
# packages and ids of the other mods: our own Curios integration class lives under our package and is allowed.
THIRD_PARTY_MARKERS = ("theillusivec4", "curiousarmorstands", "curious_armor_stands", "architectury")
# Our own Curios integration: it exists where Curios and Curious Armor Stands do (see CURIOS_TARGETS).
CURIOS_INTEGRATION = "integration/curios/CuriosArmorStandIntegration"
# Where the optional integrations exist: Advanced Stands has releases for 1.21.1 and 1.20.1 only, and Curios (with
# Curious Armor Stands) is wired on NeoForge 1.21.1 and Forge 1.20.1. Everywhere else the jar carries neither.
ADVANCED_STANDS_VERSIONS = ("1.21.1", "1.20.1")
CURIOS_TARGETS = (("neoforge", "1.21.1"), ("forge", "1.20.1"))
# Development-only GameTests must never reach the production jar.
TEST_MARKERS = ("gametest", "/structure/", "org/junit/")


def fail(message: str) -> None:
    raise SystemExit(f"JAR check failed: {message}")


def read_text(jar: zipfile.ZipFile, path: str) -> str:
    try:
        return jar.read(path).decode("utf-8")
    except KeyError:
        fail(f"missing {path}")


def no_placeholders(text: str, what: str) -> None:
    if re.search(r"\$\{[^}]+}", text):
        fail(f"{what} contains an unresolved template placeholder")


def check_toml_loader(jar: zipfile.ZipFile, args, toml_path: str, dep_type: str, loader_dep: str) -> None:
    toml = read_text(jar, toml_path)
    no_placeholders(toml, f"{args.loader} metadata")
    no_placeholders(read_text(jar, "pack.mcmeta"), "pack metadata")
    patterns = {
        "mod id": (r'modId="([^"]+)"', args.mod_id),
        "mod version": (r'version="([^"]+)"', f"{args.mod_version}+{args.minecraft_version}"),
    }
    for label, (pattern, expected) in patterns.items():
        match = re.search(pattern, toml)
        if not match or match.group(1) != expected:
            fail(f"{label} metadata should be {expected!r}")
    minecraft = re.search(rf'modId="minecraft"\s*\n{dep_type}\s*\nversionRange="\[([^\]]+)\]"', toml)
    if not minecraft or minecraft.group(1) != args.minecraft_version:
        fail(f"Minecraft dependency metadata should be [{args.minecraft_version}]")
    if not re.search(rf'modId="{loader_dep}"\s*\n{dep_type}', toml):
        fail(f"{args.loader} metadata declares no required {loader_dep} dependency")
    # Optional integrations are declared optional, never required.
    if args.minecraft_version in ADVANCED_STANDS_VERSIONS:
        optional = re.search(r'modId="advancedstands"\s*\n(?:type="optional"|mandatory=false)', toml)
        if not optional:
            fail("Advanced Stands must be declared as an optional dependency")
    elif "advancedstands" in toml:
        fail("Advanced Stands has no release for this version, its metadata must not mention it")


def check_curios_metadata(toml: str) -> None:
    """Curios and Curious Armor Stands are optional on the loaders that have them, never required."""
    for mod in ("curios", "curious_armor_stands"):
        if not re.search(rf'modId="{mod}"\s*\n(?:type="optional"|mandatory=false)', toml):
            fail(f"{mod} must be declared as an optional dependency")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--jar", required=True, type=Path)
    parser.add_argument("--minecraft-version", required=True)
    parser.add_argument("--loader", required=True)
    parser.add_argument("--java", required=True, type=int)
    parser.add_argument("--mod-id", required=True)
    parser.add_argument("--mod-version", required=True)
    args = parser.parse_args()

    if not args.jar.is_file():
        fail(f"JAR does not exist: {args.jar}")
    expected_name = f"{args.mod_id}-{args.mod_version}+{args.minecraft_version}-{args.loader}.jar"
    if args.jar.name != expected_name:
        fail(f"expected artifact name {expected_name}, found {args.jar.name}")

    with zipfile.ZipFile(args.jar) as jar:
        names = set(jar.namelist())
        access_file = None
        if args.loader == "neoforge":
            toml_path = "META-INF/neoforge.mods.toml"
            check_toml_loader(jar, args, toml_path, 'type="required"', "neoforge")
            main_class = f"{PACKAGE}/neoforge/UniversalArmorStandsSwapNeoForge.class"
            access_file = "META-INF/accesstransformer.cfg"
            if f'file="{access_file}"' not in read_text(jar, toml_path):
                fail("NeoForge metadata does not declare the access transformer")
            if (args.loader, args.minecraft_version) in CURIOS_TARGETS:
                check_curios_metadata(read_text(jar, toml_path))
            forbidden_loader_paths = ("/fabric/", "/forge/")
        elif args.loader == "forge":
            toml_path = "META-INF/mods.toml"
            check_toml_loader(jar, args, toml_path, "mandatory=true", "forge")
            main_class = f"{PACKAGE}/forge/UniversalArmorStandsSwapForge.class"
            access_file = "META-INF/accesstransformer.cfg"
            if (args.loader, args.minecraft_version) in CURIOS_TARGETS:
                check_curios_metadata(read_text(jar, toml_path))
            forbidden_loader_paths = ("/neoforge/", "/fabric/")
        elif args.loader == "fabric":
            metadata_text = read_text(jar, "fabric.mod.json")
            no_placeholders(metadata_text, "Fabric metadata")
            metadata = json.loads(metadata_text)
            if metadata.get("id") != args.mod_id:
                fail(f"Fabric mod id should be {args.mod_id!r}")
            if metadata.get("version") != f"{args.mod_version}+{args.minecraft_version}":
                fail(f"Fabric mod version should be {args.mod_version + '+' + args.minecraft_version!r}")
            depends = metadata.get("depends", {})
            if depends.get("minecraft") != f"={args.minecraft_version}":
                fail(f"Fabric Minecraft dependency should be ={args.minecraft_version!r}")
            if not depends.get("fabricloader"):
                fail("Fabric metadata declares no Fabric Loader dependency")
            if not depends.get("fabric-api"):
                fail("Fabric metadata declares no Fabric API dependency")
            if depends.get("java") != f">={args.java}":
                fail(f"Fabric Java dependency should be >={args.java}")
            if "advancedstands" in depends:
                fail("Advanced Stands must be optional on Fabric (suggests), not a hard dependency")
            if args.minecraft_version not in ADVANCED_STANDS_VERSIONS and "advancedstands" in metadata.get("suggests", {}):
                fail("Advanced Stands has no release for this version, the metadata must not suggest it")
            main_class = f"{PACKAGE}/fabric/UniversalArmorStandsSwapFabric.class"
            entrypoints = metadata.get("entrypoints", {}).get("main", [])
            if entrypoints != [main_class.removesuffix(".class").replace("/", ".")]:
                fail(f"Fabric main entrypoint should be {main_class}, found {entrypoints}")
            access_file = metadata.get("accessWidener")
            if access_file != ACCESS_FILE:
                fail(f"Fabric access widener should be {ACCESS_FILE!r}, found {access_file!r}")
            forbidden_loader_paths = ("/neoforge/", "/forge/")
        else:
            fail(f"unsupported loader: {args.loader}")

        if main_class not in names:
            fail(f"missing {args.loader} entrypoint class {main_class}")
        if access_file and access_file not in names:
            fail(f"missing access file {access_file}")
        if args.loader == "fabric" and "mixins" in metadata:
            fail("this mod declares no Mixin; a Mixin configuration slipped into the metadata")

        # Code common to every loader must be in the jar.
        for common in ("SwapRules", "ShiftSwapHandler", "StandPlatform", "Integrations",
                       "integration/IntegrationRegistry", "integration/vanilla/VanillaArmorStandIntegration",
                       "SwapAction", "SwapKeys", "TargetSupport", "network/SwapKeysPayload",
                       "client/SwapKeyMappings", "client/SwapKeyReporter"):
            if f"{PACKAGE}/{common}.class" not in names:
                fail(f"missing common class {common}")
        has_advanced_stands = f"{PACKAGE}/integration/advancedstands/AdvancedStandsIntegration.class" in names
        if args.minecraft_version in ADVANCED_STANDS_VERSIONS and not has_advanced_stands:
            fail("missing common class integration/advancedstands/AdvancedStandsIntegration")
        if args.minecraft_version not in ADVANCED_STANDS_VERSIONS and any("advancedstands" in name.lower() for name in names):
            fail("this version has no Advanced Stands release, the jar must not carry its integration")

        # Curios exists on the targets listed above only; nowhere else the jar may carry its integration, or mention it.
        has_curios_class = f"{PACKAGE}/{CURIOS_INTEGRATION}.class" in names
        wants_curios = (args.loader, args.minecraft_version) in CURIOS_TARGETS
        if wants_curios and not has_curios_class:
            fail(f"missing {args.loader} Curios integration class {CURIOS_INTEGRATION}")
        if not wants_curios and any("curios" in name.lower() for name in names):
            fail("only NeoForge 1.21.1 and Forge 1.20.1 carry the Curios integration")

        lowered = [name.lower() for name in names]
        if any(path in f"/{name}" for path in forbidden_loader_paths for name in lowered):
            fail("artifact contains classes or metadata for another loader")
        forbidden_prefixes = (
            "net/minecraft/", "net/neoforged/", "net/fabricmc/", "net/minecraftforge/",
            "org/spongepowered/", "org/junit/", "org/gradle/", "com/mojang/",
        )
        bundled = [name for name in names if name.endswith(".class") and name.startswith(forbidden_prefixes)]
        if bundled:
            fail(f"artifact bundles a game, loader, test, or build dependency class: {bundled[0]}")
        if any(name.startswith("META-INF/jarjar/") for name in names):
            fail("artifact bundles nested dependency metadata")
        if any(name.endswith(".jar") for name in lowered):
            fail("artifact bundles a nested jar")

        # Only our own package and metadata: nothing of Advanced Stands (its integration here is our own code under our
        # package), Curios or Architectury, and no test code or structures.
        for name in sorted(lowered):
            if name.endswith("/"):
                continue
            if not name.startswith((PACKAGE, f"assets/{args.mod_id}/", "meta-inf/", "pack.mcmeta", "fabric.mod.json",
                                    ACCESS_FILE.lower())):
                fail(f"unexpected entry outside the mod's own package: {name}")
            if any(marker in name for marker in THIRD_PARTY_MARKERS + TEST_MARKERS):
                fail(f"artifact contains a third-party or test entry: {name}")

        class_entries = [name for name in names if name.endswith(".class")]
        expected_major = args.java + 44
        for name in class_entries:
            data = jar.read(name)
            if len(data) < 8 or data[:4] != b"\xca\xfe\xba\xbe":
                fail(f"invalid class file: {name}")
            major = int.from_bytes(data[6:8], "big")
            if major != expected_major:
                fail(f"{name} targets class-file major {major}; expected Java {args.java} ({expected_major})")

    print(f"Validated {args.jar}: {args.loader} {args.minecraft_version}, Java {args.java}, "
          f"mod {args.mod_version}, {len(class_entries)} classes (major {expected_major}).")


if __name__ == "__main__":
    main()
