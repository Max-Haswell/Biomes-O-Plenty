#!/usr/bin/env python3
"""Static consistency checks for the Biomes O' Plenty repository.

The mod has no test suite and cannot be verified by compilation in every environment, so this
script covers the mistakes that are otherwise only found by running the game:

  1. Localisation drift      - keys that exist in en_US.lang but are missing from other languages
                               (and keys that no longer exist at all).
  2. Missing textures        - ``registerIcon("biomesoplenty:...")`` / ResourceLocation literals
                               without a matching file under src/main/resources/assets.
  3. World-gen feature drift - ``@BiomeFeature`` fields without a generator in
                               WorldGenFieldAssociation (the feature would silently never generate)
                               and generators without a field (dead registration).

Usage:
    python3 tools/validate_assets.py [--strict]

Exit code is 0 when only warnings are reported, 1 when ``--strict`` is passed and any problem exists.
"""

import os
import re
import sys
import glob

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "biomesoplenty")
LANG_DIR = os.path.join(ASSETS, "lang")
JAVA_MAIN = os.path.join(ROOT, "src", "main", "java")

# Languages that are known to be incomplete; their drift is reported as a warning only.
KNOWN_INCOMPLETE = {"nl_NL", "pl_PL", "zh_CN", "zh_TW"}

warnings = []
errors = []


def warn(message):
    warnings.append(message)


def error(message):
    errors.append(message)


def read_lang_keys(path):
    keys = {}
    with open(path, encoding="utf-8", errors="replace") as handle:
        for line in handle:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            key, value = line.split("=", 1)
            keys[key.strip()] = value.strip()
    return keys


def check_lang():
    base_path = os.path.join(LANG_DIR, "en_US.lang")
    if not os.path.isfile(base_path):
        error("lang: en_US.lang is missing")
        return

    base = read_lang_keys(base_path)
    print("lang: en_US.lang has %d keys" % len(base))

    for path in sorted(glob.glob(os.path.join(LANG_DIR, "*.lang"))):
        locale = os.path.splitext(os.path.basename(path))[0]
        if locale == "en_US":
            continue

        keys = read_lang_keys(path)
        missing = sorted(set(base) - set(keys))
        extra = sorted(set(keys) - set(base))
        coverage = 100.0 * len(set(base) & set(keys)) / len(base) if base else 100.0

        print("lang: %-6s coverage %5.1f%% (%d missing, %d stale)"
              % (locale, coverage, len(missing), len(extra)))

        if extra:
            warn("lang/%s: %d stale keys that no longer exist in en_US.lang (e.g. %s)"
                 % (locale, len(extra), ", ".join(extra[:5])))

        if missing:
            message = "lang/%s: %d keys missing (e.g. %s)" % (locale, len(missing), ", ".join(missing[:5]))
            # Missing keys fall back to English at runtime, so a partial translation is a warning.
            # Only a file that matches almost nothing is an error: none of its entries can ever be
            # shown, i.e. the translation has to be redone.
            if coverage < 5.0:
                error(message + " - the file predates the current key scheme and needs retranslating")
            else:
                warn(message)


def check_textures():
    references = set()

    for path in glob.glob(os.path.join(JAVA_MAIN, "**", "*.java"), recursive=True):
        with open(path, encoding="utf-8", errors="replace") as handle:
            source = handle.read()

        for match in re.finditer(r'registerIcon\(\s*"([^"]+)"\s*(\+?)', source):
            if match.group(2) == "+":
                continue  # name is composed at runtime, e.g. "biomesoplenty:leaves_" + meta
            references.add((match.group(1), path))
        for match in re.finditer(r'new ResourceLocation\(\s*"biomesoplenty:([^"]+)"\s*(\)?)', source):
            if match.group(2) != ")":
                continue
            references.add((match.group(1), path))

    # Index every texture once: full path without extension plus bare file name.
    texture_paths = set()
    texture_names = set()
    for path in glob.glob(os.path.join(ASSETS, "**", "*.png"), recursive=True):
        relative = os.path.relpath(path, ASSETS).replace(os.sep, "/")[:-4]
        texture_paths.add(relative)
        texture_names.add(relative.split("/")[-1])

    checked = 0
    missing = 0

    for reference, path in sorted(references):
        name = reference.split(":")[-1].strip()

        # Skip dynamically composed icon names such as "biomesoplenty:" + index.
        if not name or name.endswith(":") or name.endswith("/"):
            continue

        # ResourceLocation paths are written with the file extension, icon names without it.
        if name.endswith(".png"):
            name = name[:-4]

        checked += 1

        if name in texture_paths or name in texture_names:
            continue
        if any(candidate.endswith("/" + name) for candidate in texture_paths):
            continue

        missing += 1
        warn("texture: %r referenced from %s has no file in assets"
             % (reference, os.path.relpath(path, ROOT)))

    print("textures: %d references checked, %d unresolved" % (checked, missing))


def check_features():
    association = os.path.join(JAVA_MAIN, "biomesoplenty", "common", "world", "generation",
                               "WorldGenFieldAssociation.java")
    with open(association, encoding="utf-8") as handle:
        source = handle.read()

    generators = set(re.findall(r'associateFeature(?:Forced)?\("([A-Za-z0-9_]+)"', source))

    all_fields = set()
    numeric_fields = set()

    for path in glob.glob(os.path.join(JAVA_MAIN, "**", "*Features*.java"), recursive=True):
        with open(path, encoding="utf-8", errors="replace") as handle:
            for line in handle:
                match = re.search(r"@BiomeFeature\s+public\s+(\w+)\s+(\w+)\s*=", line)
                if match:
                    all_fields.add(match.group(2))
                    if match.group(1) != "boolean":
                        numeric_fields.add(match.group(2))

    # Booleans are switches (generateAsh, generateMelons …) read directly by the decorators; only
    # numeric counts describe a generator that must be registered in WorldGenFieldAssociation.
    for name in sorted(numeric_fields - generators):
        warn("features: count field %r has no generator registered in WorldGenFieldAssociation" % name)
    for name in sorted(generators - all_fields):
        warn("features: generator %r has no matching @BiomeFeature field" % name)

    print("features: %d generators, %d fields (%d numeric)" % (len(generators), len(all_fields), len(numeric_fields)))


def main():
    check_lang()
    print()
    check_textures()
    print()
    check_features()
    print()

    for message in warnings:
        print("WARN  " + message)
    for message in errors:
        print("ERROR " + message)

    print()
    print("%d warning(s), %d error(s)" % (len(warnings), len(errors)))

    if errors:
        return 1
    if "--strict" in sys.argv and warnings:
        return 1

    return 0


if __name__ == "__main__":
    sys.exit(main())
