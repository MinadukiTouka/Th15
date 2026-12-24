#!/usr/bin/env python3
"""Build the trial English diff pack from a reviewed thcrap lang_en snapshot.

Source inputs (kept outside git because they are third-party data):
  --thcrap-dir   thcrap lang_en files.js, *.msg.jdiff, spells.js, musiccmt.js, themes.js
  --png-dir      English PNGs downloaded by the paths in files.js (under th15/)
  --msg-dir      original Japanese MSG files, straight from the user's th15.dat

The output contains only English text replacements and PNG overlays that fit
the existing native overlay format. No original th15.dat is embedded. Ruby
pseudo-lines are omitted and eleven PNGs whose dimensions/atlas layout the
loader rejects are excluded. pause_title.png is centered to the original atlas
size, and title_item00.png combines the original main menu with thcrap's
translated Shot/Bomb hints and resume prompt.
"""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import struct
import zipfile
from pathlib import Path


ROOT = Path(__file__).resolve().parent.parent

# Measured by decoding the original th15.dat ANM textures and comparing each
# English PNG's dimensions and horizontal slice layout. These are deliberately
# not installed: the current renderer would reject them and keep the Japanese
# source texture. (The two ".v1.00a." files are alternate old-version names,
# not part of the 1.00b set.)
INCOMPATIBLE_PNG = {
    "ascii/loading.png",                 # 256x63 vs original 256x256
    "face/enemy7/face07n2.png",           # geometry changed
    "face/pl02/face_pl02hp.png",          # geometry changed
    "front/logo/st01logo.png",            # vertical/mixed-slice atlas
    "front/logo/st02logo.png",
    "front/logo/st03logo.png",
    "front/logo/st04logo.png",
    "front/logo/st05logo.png",
    "front/logo/st06logo.png",
    "front/logo/st07logo.png",
    "title/title_logo.png",               # 1264x812 vs original 600x730
}

def adapt_png(name: str, data: bytes) -> bytes:
    """Fit the English pause-title atlas into the original 256px texture.

    thcrap supplies it at 192x256 for its patched renderer. The original TH15
    atlas slot is 256x256; centering the smaller transparent image preserves
    proportions and lets the unchanged ANM sprites show the translated labels.
    """
    if name != "ascii/pause_title.png":
        return data
    from PIL import Image
    image = Image.open(io.BytesIO(data)).convert("RGBA")
    if image.size != (192, 256):
        raise ValueError(f"unexpected English pause title size: {image.size}")
    canvas = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    canvas.alpha_composite(image, (32, 0))
    out = io.BytesIO()
    canvas.save(out, format="PNG", optimize=False)
    return out.getvalue()


def compose_title_item(english_png: bytes, original_png: Path) -> bytes:
    """Keep the original main menu while taking thcrap's resume translations.

    thcrap's English title_item00.png leaves the main-menu area transparent
    because its Windows runtime supplies those labels separately. Our renderer
    uses this one atlas directly, so take the whole original image and replace
    only the right-side regions translated by thcrap:
      * y 0..123: Shot / Bomb button hints (keep original Slow / Pause at 124+)
      * y 560..849: resume-from-save prompt, Yes / No, checkpoint available.
    The English PNG is RGBA, so transparent margins in those rectangles also
    erase the original Japanese pixels instead of leaving ghosts underneath.
    """
    from PIL import Image
    english = Image.open(io.BytesIO(english_png)).convert("RGBA")
    original = Image.open(original_png).convert("RGBA")
    if english.size != (1024, 1024) or original.size != (1024, 1024):
        raise ValueError("unexpected title_item00 atlas dimensions")
    merged = original.copy()
    for left, top, right, bottom in ((512, 0, 1024, 124), (512, 560, 1024, 850)):
        merged.paste(english.crop((left, top, right, bottom)), (left, top))
    out = io.BytesIO()
    merged.save(out, format="PNG", optimize=False)
    return out.getvalue()


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def flatten_thcrap(s: str) -> str:
    """Mirror layout_tokenize/layout_process enough to keep visible text only.

    <commands$visible$tab-width...> keeps parameter 1 except for the 's'
    command (ts tab definitions suppress drawing). Formatting is not portable
    to the current renderer, so this trial deliberately drops it.
    """
    out = []
    i = 0
    while i < len(s):
        if s[i] != "<":
            out.append(s[i])
            i += 1
            continue
        j = i + 1
        depth = 0
        args = []
        start = j
        while j < len(s):
            ch = s[j]
            if ch == "<":
                depth += 1
            elif ch == ">":
                depth -= 1
            if (depth == 0 and ch == "$") or (depth == -1 and ch == ">"):
                args.append(s[start:j])
                start = j + 1
                if depth == -1:
                    break
            j += 1
        if len(args) > 1 and depth == -1:
            commands, visible = args[0], args[1]
            if "s" not in commands:
                out.append(flatten_thcrap(visible))
            i = start
        else:
            out.append("<")
            i += 1
    return "".join(out).replace("%%", "%")


def for_engine(s: str) -> str:
    """Flatten markup and replace the few characters CP932 cannot represent."""
    s = flatten_thcrap(s)
    return (s.replace("\u2009", " ")
             .replace("\u2014", "-")
             .replace("\u014d", "o")
             .replace("\u2018", "'")
             .replace("\u2019", "'")
             .replace("\u201c", '"')
             .replace("\u201d", '"'))


def wrap_dialogue(lines: list[str], columns: int = 74) -> list[str]:
    """Wrap only lines that overflow the renderer's real English glyph budget.

    The native 32px font has a fixed 16px advance. A CP932 single-byte ASCII
    character therefore occupies 16px; a double-byte glyph occupies 32px, so
    the conservative width budget is the encoded byte length (max 74 bytes =
    1184px). Existing thcrap line breaks are kept whenever each line already
    fits; otherwise that box is reflowed at word boundaries. The engine has
    only two text positions per box, so the result must still be at most two
    lines (the caller asserts this for every converted message).
    """
    def width(value: str) -> int:
        return len(value.encode("cp932"))

    if all(width(line) <= columns for line in lines):
        return lines
    text = " ".join(part.strip() for part in lines if part.strip())
    wrapped = []
    current = ""
    for word in text.split():
        if width(word) > columns:
            raise ValueError(f"dialogue word wider than {columns}: {word!r}")
        candidate = word if not current else current + " " + word
        if width(candidate) <= columns:
            current = candidate
        else:
            wrapped.append(current)
            current = word
    if current:
        wrapped.append(current)
    if not wrapped or len(wrapped) > 2:
        raise ValueError(f"dialogue cannot fit two lines at {columns} columns: {lines!r}")
    return wrapped


def encrypt(plain: bytes) -> bytes:
    out = bytearray()
    key, step = 0x77, 7
    for byte in plain:
        out.append(byte ^ key)
        key = (key + step) & 0xFF
        step = (step + 0x10) & 0xFF
    out.append(key)  # encrypted NUL terminator
    return bytes(out)


def decode_message(payload: bytes) -> str:
    out = bytearray()
    key, step = 0x77, 7
    for byte in payload:
        plain = byte ^ key
        key = (key + step) & 0xFF
        step = (step + 0x10) & 0xFF
        if not plain:
            break
        out.append(plain)
    return out.decode("cp932")


def convert_message(original: bytes, diff: dict, name: str) -> tuple[bytes, dict]:
    count = struct.unpack_from("<I", original, 0)[0]
    scripts = []
    for i in range(count):
        pos, flag = struct.unpack_from("<II", original, 4 + i * 8)
        ins = []
        while True:
            at = pos
            time, op, length = struct.unpack_from("<HBB", original, at)
            payload = original[at + 4:at + 4 + length]
            ins.append((time, op, payload, original[at:at + 4 + length]))
            pos += 4 + length
            if op == 0:
                break
        scripts.append((flag, ins))
    rebuilt = []
    replaced = ruby_omitted = 0
    for bi, (flag, ins) in enumerate(scripts):
        out = bytearray()
        i = 0
        while i < len(ins):
            time, op, payload, raw = ins[i]
            if op not in (3, 15, 16, 17):
                out += raw
                i += 1
                continue
            j = i + 1
            while j < len(ins) and ins[j][1] == op and ins[j][0] == time:
                j += 1
            lines = diff.get(str(bi), {}).get(f"{time}_0")
            if lines is None:
                raise ValueError(f"{name}: no thcrap diff for dialogue group {bi}/{time}")
            replaced += 1
            if op == 17:
                visible = []
                for line in lines["lines"]:
                    if line.startswith("|"):
                        ruby_omitted += 1
                        continue
                    visible.append(for_engine(line))
                output_lines = wrap_dialogue(visible)
            else:
                output_lines = []
                for line in lines["lines"]:
                    if line.startswith("|"):
                        ruby_omitted += 1
                        continue
                    output_lines.append(for_engine(line))
            for line in output_lines:
                if line.startswith("|"):
                    raise ValueError(f"{name}: ruby pseudo-line survived flattening")
                plain = line.encode("cp932")
                if not plain or len(plain) >= 254:
                    raise ValueError(f"{name}: empty or oversized line: {line!r}")
                cipher = encrypt(plain)
                out += struct.pack("<HBB", time, op, len(cipher)) + cipher
            i = j
        rebuilt.append((flag, bytes(out)))

    # Every translated group must have been consumed.
    expected = sum(len(v) for v in diff.values())
    if replaced != expected:
        raise ValueError(f"{name}: applied {replaced}/{expected} diff groups")
    result = bytearray(struct.pack("<I", count))
    pos = 4 + count * 8
    for flag, body in rebuilt:
        result += struct.pack("<II", pos, flag)
        pos += len(body)
    for _, body in rebuilt:
        result += body
    data = bytes(result)
    # Same structural checks as the game's MessageProgram::open.
    again = struct.unpack_from("<I", data, 0)[0]
    assert again == count and 4 + again * 8 <= len(data)
    for bi in range(again):
        pos, flag = struct.unpack_from("<II", data, 4 + bi * 8)
        assert pos >= 4 + again * 8
        seen = 0
        while True:
            assert pos + 4 <= len(data)
            _, op, length = struct.unpack_from("<HBB", data, pos)
            assert pos + 4 + length <= len(data)
            if op in (3, 15, 16, 17):
                decode_message(data[pos + 4:pos + 4 + length])
            pos += 4 + length
            if op == 0:
                break
            seen += 1
            assert seen < 100000
    return data, {"replacedGroups": replaced, "rubyOmitted": ruby_omitted}


def build_music(thcrap_dir: Path, jp_dir: Path) -> tuple[bytes, int]:
    themes = json.loads((thcrap_dir / "themes.js").read_text(encoding="utf-8"))
    comments = json.loads((thcrap_dir / "musiccmt.js").read_text(encoding="utf-8"))
    original = (jp_dir / "musiccmt.txt").read_bytes().decode("cp932").splitlines()
    entries = []
    current = None
    for line in original:
        if line.startswith("@"):
            current = [line]
            entries.append(current)
        elif current is not None:
            current.append(line)
    out = []
    for entry in entries:
        file = entry[0][1:]
        match = re.match(r"^No\.\s*(\d+)", entry[1])
        if not match:
            raise ValueError(f"music title without number: {file}")
        number = int(match.group(1))
        title = themes.get(f"th15_{number:02}")
        if not title:
            raise ValueError(f"missing theme title for track {number}")
        replacement = comments.get(str(number))
        if not replacement or replacement[0] != "@":
            raise ValueError(f"missing thcrap music comments for track {number}")
        # MusicComments::open() looks for a literal '@' at the start of every
        # entry's path line, then reads the rest of that line as the file.
        # Keep the marker; omitting it makes the catalog empty at startup.
        lines = ["@" + file, f"No. {number}  {for_engine(title)}"]
        # The native line reader skips all consecutive CR/LF bytes after each
        # line, so a truly empty line would collapse with its neighbours and
        # the fixed eight-comment parser would desynchronize. Use the same
        # full-width blank glyph as the Japanese file (it also preserves the
        # indented blank-line look in the Music Room).
        body = [for_engine(line) or "\u3000" for line in replacement[1:]]
        if len(body) > 8:
            raise ValueError(f"too many music comment lines for track {number}")
        lines += body + ["\u3000"] * (8 - len(body))
        for line in lines:
            line.encode("cp932")
        out.extend(lines)
    if len(entries) != 17:
        raise ValueError(f"expected 17 music entries, got {len(entries)}")
    encoded = ("\n".join(out) + "\n").encode("cp932")
    if encoded.count(b"@bgm/th15_") != 17 or not encoded.startswith(b"@bgm/th15_"):
        raise ValueError("music catalog lost its '@' entry markers")
    # Mirror MusicComments::open(): after each line all consecutive newline
    # bytes are skipped. This catches both missing markers and adjacent empty
    # lines (which would make the fixed eight-line records desynchronize).
    at = 0
    parsed = 0
    while at < len(encoded):
        if encoded[at] != 64:
            while at < len(encoded) and encoded[at] not in (10, 13):
                at += 1
            while at < len(encoded) and encoded[at] in (10, 13):
                at += 1
            continue
        at += 1
        for maximum in (64, 256) + (256,) * 8:
            start = at
            while at < len(encoded) and encoded[at] not in (10, 13):
                at += 1
            if at == len(encoded) or at - start >= maximum:
                raise ValueError("generated music catalog fails the native line reader")
            while at < len(encoded) and encoded[at] in (10, 13):
                at += 1
        parsed += 1
    if parsed != 17:
        raise ValueError(f"native parser would read {parsed}/17 music entries")
    return encoded, len(entries)


def build_spellmap(thcrap_dir: Path) -> tuple[bytes, int]:
    """Map the CP932 Japanese names from the approved zh dictionary to English.

    thcrap spells.js is indexed by the game's numeric spell IDs and contains
    one duplicate English name. The Chinese dictionary holds each original
    name once. Removing only that duplicate preserves the official order and
    yields 60 original Japanese keys -> 60 unique English names.
    """
    with zipfile.ZipFile(ROOT / "localization/assets/i18n/th15_zh.zip") as package:
        dictionary = json.loads(package.read("spellCard.txt").decode("utf-8-sig"))
    japanese = list(dictionary)[2:]
    table = json.loads((thcrap_dir / "spells.js").read_text(encoding="utf-8"))
    values = [table[key] for key in sorted(table, key=int)]
    unique = [value for i, value in enumerate(values) if i == 0 or value != values[i - 1]]
    if len(japanese) != 60 or len(unique) != 60:
        raise ValueError(f"spell mapping count mismatch: {len(japanese)}/{len(unique)}")
    blob = bytearray(b"TH15ENSP")
    entries = []
    for jp, en in zip(japanese, unique):
        en = for_engine(en).replace("Saké", "Sake")
        key, value = jp.encode("cp932"), en.encode("cp932")
        if not key or not value or len(key) >= 0x10000 or len(value) >= 0x10000:
            raise ValueError(f"invalid spell mapping: {jp!r} -> {en!r}")
        entries.append((key, value))
    entries.sort(key=lambda pair: pair[0])
    blob += struct.pack("<I", len(entries))
    for key, value in entries:
        blob += struct.pack("<HH", len(key), len(value)) + key + value
    lines = ["// Generated by tools/build_en_i18n_pack.py from thcrap lang_en spells.js.",
             "// Original Japanese spell names come from the approved zh dictionary keys.",
             "static const unsigned char en_spellmap_blob[] = {"]
    for i in range(0, len(blob), 24):
        lines.append(",".join(str(x) for x in blob[i:i + 24]) + ",")
    lines.append("};")
    return ("\n".join(lines) + "\n").encode("ascii"), len(entries)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--thcrap-dir", type=Path, default=ROOT / ".build-tmp/thcrap-lang-en")
    ap.add_argument("--png-dir", type=Path, default=ROOT / ".build-tmp/thcrap-en-png")
    ap.add_argument("--msg-dir", type=Path, default=ROOT / ".build-tmp/th15-input/jp-base")
    ap.add_argument("--title-original", type=Path,
                    default=ROOT / ".build-tmp/title_item00-original.png")
    ap.add_argument("--pack", type=Path, default=ROOT / "localization/assets/i18n/th15_en.zip")
    ap.add_argument("--manifest", type=Path, default=ROOT / "localization/en/manifest.json")
    ap.add_argument("--generated-dir", type=Path, default=ROOT / "th15-port/android-host/generated")
    args = ap.parse_args()

    entries = {}
    sources = {}
    msgs = {}
    for source in sorted(args.thcrap_dir.glob("*.msg.jdiff")):
        name = source.name[:-len(".jdiff")]
        diff = json.loads(source.read_text(encoding="utf-8"))
        original = (args.msg_dir / name).read_bytes()
        data, stats = convert_message(original, diff, name)
        entries[f"data/{name}"] = data
        sources[f"th15/{name}.jdiff"] = sha(source.read_bytes())
        msgs[name] = stats
    if len(msgs) != 36:
        raise SystemExit(f"expected 36 MSG diffs, got {len(msgs)}")

    music, count = build_music(args.thcrap_dir, args.msg_dir)
    entries["data/musiccmt.txt"] = music
    for name in ("musiccmt.js", "themes.js", "spells.js", "files.js"):
        sources[f"th15/{name}"] = sha((args.thcrap_dir / name).read_bytes())
    strings_source = (args.thcrap_dir / "stringdefs.js").read_bytes()
    strings = json.loads(strings_source.decode("utf-8-sig"))
    music_warning = [for_engine(strings[f"th10 Music Room spoiler {i}"]) for i in range(1, 6)]
    expected_warnings = [
        "** Selected song has not yet been played in-game **",
        "Song comments may contain spoilers.",
        "Do you still wish to play this song?",
        "If you would like to play, please press the button again.",
        "If you do not want to play, please move the cursor.",
    ]
    if music_warning != expected_warnings:
        raise SystemExit("thcrap Music Room warning strings changed; update native english_music_warning")
    sources["th15/stringdefs.js"] = sha(strings_source)

    png_names = sorted(p.relative_to(args.png_dir).as_posix() for p in args.png_dir.rglob("*.png"))
    excluded_alt = []
    included_png = []
    excluded = []
    adapted_png = {}
    for name in png_names:
        if ".v1.00a." in Path(name).name:
            excluded_alt.append(name)
        elif name in INCOMPATIBLE_PNG:
            excluded.append(name)
        else:
            raw_png = (args.png_dir / name).read_bytes()
            if not raw_png.startswith(b"\x89PNG\r\n\x1a\n"):
                raise SystemExit(f"not a PNG: {name}")
            if name == "title/title_item00.png":
                data = compose_title_item(raw_png, args.title_original)
            else:
                data = adapt_png(name, raw_png)
            entries[f"data/{name}"] = data
            included_png.append(name)
            sources[f"th15/{name}"] = sha(raw_png)
            if data != raw_png:
                if name == "title/title_item00.png":
                    adapted_png[name] = {
                        "size": [1024, 1024],
                        "base": "original TH15 title/title_item00.png",
                        "baseSha256": sha(args.title_original.read_bytes()),
                        "overlay": [[512, 0, 1024, 124], [512, 560, 1024, 850]],
                        "reason": "restore original main menu; take English Shot/Bomb hints and resume/Yes/No/save prompt",
                    }
                else:
                    adapted_png[name] = {"sourceSize": [192, 256], "targetSize": [256, 256],
                                         "placement": [32, 0], "reason": "centered to original ANM texture dimensions"}
    missing_exclusions = INCOMPATIBLE_PNG - set(excluded)
    if missing_exclusions:
        raise SystemExit(f"missing expected excluded PNGs: {sorted(missing_exclusions)}")
    if len(png_names) != 70 or len(included_png) != 57 or len(excluded) != 11 or len(excluded_alt) != 2:
        raise SystemExit(f"unexpected PNG counts: all={len(png_names)} included={len(included_png)} excluded={excluded}")

    notice = (
        "English translation data derived from Touhou Patch Center's thcrap "
        "lang_en pack (https://www.thpatch.net/).\n"
        "Contributors: Touhou Patch Center lang_en translators.\n"
        "License: Creative Commons Attribution-ShareAlike 4.0 International "
        "(https://creativecommons.org/licenses/by-sa/4.0/).\n"
        "Changes: converted jdiff to TH15 MSG, word-wrapped long dialogue, "
        "stripped thcrap layout markup, omitted 16 ruby pseudo-lines, replaced "
        "non-CP932 punctuation, adapted pause_title.png, combined title_item00.png "
        "with the original menu, and excluded PNGs incompatible with this renderer.\n"
        "The translation is not original game text and does not grant rights to "
        "ZUN's original game.\n"
    ).encode("utf-8")
    entries["NOTICE.txt"] = notice

    args.pack.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(args.pack, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as package:
        for name in sorted(entries):
            zi = zipfile.ZipInfo(name, date_time=(2026, 12, 23, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = 0o644 << 16
            zi.create_system = 3
            package.writestr(zi, entries[name], compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)

    generated, spell_count = build_spellmap(args.thcrap_dir)
    args.generated_dir.mkdir(parents=True, exist_ok=True)
    (args.generated_dir / "en_spellmap.inc").write_bytes(generated)
    args.manifest.parent.mkdir(parents=True, exist_ok=True)
    manifest = {
        "format": "th15-i18n-diff-v1",
        "language": "en",
        "displayName": "English (thcrap lang_en, experimental)",
        "baseVersion": "1.00b",
        "source": "Touhou Patch Center thcrap lang_en",
        "sourceLicense": "CC-BY-SA-4.0 (translations); thcrap software is Unlicense",
        "packSha256": sha(args.pack.read_bytes()),
        "packBytes": args.pack.stat().st_size,
        "entryCount": len(entries),
        "messageFiles": len(msgs),
        "replacedGroups": sum(x["replacedGroups"] for x in msgs.values()),
        "rubyOmitted": sum(x["rubyOmitted"] for x in msgs.values()),
        "dialogueWrapColumns": 74,
        "dialogueGlyphAdvancePx": 16,
        "dialogueHorizontalShiftPx": 350,
        "dialogueBalloonMaxWidth": 1200,
        "musicEntries": count,
        "musicWarningSource": "thcrap lang_en stringdefs.js: th10 Music Room spoiler 1..5",
        "musicWarningEnglish": music_warning,
        "spellNames": spell_count,
        "pngIncluded": len(included_png),
        "pngAdapted": adapted_png,
        "pngExcludedIncompatible": sorted(set(excluded) & INCOMPATIBLE_PNG),
        "pngExcludedOldVersionName": sorted(excluded_alt),
        "sourcesSha256": dict(sorted(sources.items())),
        "entries": [{"path": name, "bytes": len(entries[name]), "sha256": sha(entries[name])}
                    for name in sorted(entries)],
    }
    args.manifest.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"pack={args.pack} bytes={args.pack.stat().st_size} sha256={manifest['packSha256']}")
    print(f"entries={len(entries)} msg={len(msgs)} groups={manifest['replacedGroups']} "
          f"ruby_omitted={manifest['rubyOmitted']} music={count} spells={spell_count}")
    print(f"png included={len(included_png)} excluded12={len(excluded)} old-version={len(excluded_alt)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
