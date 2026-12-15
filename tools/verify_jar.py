#!/usr/bin/env python3
import sys
import zipfile
from pathlib import Path


def fail(message):
    print("VERIFY ERROR: " + message, file=sys.stderr)
    raise SystemExit(1)


def main():
    if len(sys.argv) != 3:
        fail("usage: verify_jar.py MIDlet.jar MIDlet.jad")

    jar_path = Path(sys.argv[1])
    jad_path = Path(sys.argv[2])
    if not jar_path.is_file() or not jad_path.is_file():
        fail("JAR or JAD file is missing")

    expected_assets = [
        "assets/player.png", "assets/tiles.png", "assets/tree.png",
        "assets/pond.png", "assets/rock.png", "assets/fence.png",
    ]

    with zipfile.ZipFile(str(jar_path), "r") as archive:
        names = archive.namelist()
        if "META-INF/MANIFEST.MF" not in names:
            fail("manifest is missing")
        classes = [name for name in names if name.endswith(".class")]
        if not classes:
            fail("no class files found")
        if "harvest/HarvestMIDlet.class" not in names:
            fail("MIDlet entry class is missing")

        for name in classes:
            data = archive.read(name)
            if len(data) < 8 or data[0:4] != b"\xca\xfe\xba\xbe":
                fail("invalid class file: " + name)
            if int.from_bytes(data[6:8], "big") > 47:
                fail("class file is newer than the CLDC-era class format: " + name)

        manifest = archive.read("META-INF/MANIFEST.MF").decode("utf-8", "replace")
        required = [
            "Manifest-Version:", "MIDlet-Name:", "MIDlet-Version:",
            "MIDlet-Vendor:", "MIDlet-1:", "MicroEdition-Profile:",
            "MicroEdition-Configuration:",
        ]
        for attribute in required:
            matches = [line for line in manifest.splitlines()
                       if line.startswith(attribute)]
            if len(matches) != 1:
                fail("manifest must contain exactly one " + attribute)
        if "MIDlet-1: Harvest Chronicles,,harvest.HarvestMIDlet" not in manifest:
            fail("MIDlet-1 manifest entry is incorrect")

        for asset in expected_assets:
            if asset not in names:
                fail("missing game asset: " + asset)
            if not archive.read(asset).startswith(b"\x89PNG\r\n\x1a\n"):
                fail("invalid PNG asset: " + asset)

    jad = jad_path.read_text(encoding="utf-8")
    expected_size = jar_path.stat().st_size
    size_line = [line for line in jad.splitlines()
                 if line.startswith("MIDlet-Jar-Size: ")]
    if len(size_line) != 1:
        fail("JAD must contain exactly one MIDlet-Jar-Size")
    try:
        actual_size = int(size_line[0].split(":", 1)[1].strip())
    except ValueError:
        fail("MIDlet-Jar-Size is not an integer")
    if actual_size != expected_size:
        fail("JAD size does not match the JAR")

    print("JAR verified: %d classes and %d PNG assets, %d bytes"
          % (len(classes), len(expected_assets), expected_size))


if __name__ == "__main__":
    main()
