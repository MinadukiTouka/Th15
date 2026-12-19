#!/usr/bin/env python3
"""Build the built-in TH15 Simplified-Chinese diff pack from the supplied SDB.

Input is the read-only SQLite translate overlay from the Chinese fan patch
(喵玉汉化组 / THB学园, 2015-12-23). Output is a deterministic zip containing only
the 104 replacement files, plus a manifest and generated font tables.

The base Japanese th15.dat is NEVER written into the pack or APK.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import sqlite3
import struct
import zipfile
from pathlib import Path


EXPECTED_SDB_SHA256 = "048bdd1686bab1ac6bf666627f18e5b68eafee7c06b0053017740246cc22ac6d"

# CP932 strings still produced by the C++ host rather than by a localized data
# file. They cannot be patched through th15.sdb. In Chinese mode they are
# transcoded to GBK (the Japanese original stays readable; no invented Chinese
# translation). The final title is the one of 61 ECL spell names that the fan
# dictionary does not translate; it too falls back to its original Japanese.
LEGACY_CP932_FALLBACKS = [
    "\u3000",
    "\u3000\u3000＊＊選択した曲はまだゲーム中で再生されていません＊＊",
    " ",
    "\u3000\u3000\u3000\u3000曲のコメントがネタバレになる恐れがあります。",
    "\u3000\u3000\u3000\u3000\u3000\u3000\u3000\u3000\u3000それでも再生しますか？",
    "\u3000",
    "\u3000\u3000\u3000再生したい方は、もう一度決定ボタンを押してください。",
    "\u3000\u3000\u3000再生したくない方は、カーソルを移動してください。",
    "氷符「アルティメットブリザード」",
]


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def message_strings(data: bytes) -> list[str]:
    """Extract decoded display strings from a TH15 MSG file (CP932/GBK bytes).

    Opcode 17 = dialogue line, 15/16 = standalone, 3 = ending text line.
    Each payload uses the same rolling XOR stream as MessageInstruction::text.
    """
    if len(data) < 4:
        raise ValueError("truncated MSG")
    count = struct.unpack_from("<I", data, 0)[0]
    if count > (len(data) - 4) // 8:
        raise ValueError("invalid MSG directory")
    out: list[str] = []
    for i in range(count):
        offset, _ = struct.unpack_from("<II", data, 4 + i * 8)
        if offset < 4 + count * 8 or offset > len(data):
            raise ValueError("invalid MSG script offset")
        for _ in range(1_000_000):
            if offset + 4 > len(data):
                raise ValueError("truncated MSG instruction")
            _, opcode, length = struct.unpack_from("<HBB", data, offset)
            if offset + 4 + length > len(data):
                raise ValueError("truncated MSG payload")
            payload = data[offset + 4 : offset + 4 + length]
            offset += 4 + length
            if opcode in (3, 15, 16, 17):
                plain = bytearray()
                key, step = 0x77, 7
                for byte in payload:
                    byte ^= key
                    key = (key + step) & 0xFF
                    step = (step + 0x10) & 0xFF
                    if not byte:
                        break
                    plain.append(byte)
                out.append(bytes(plain).decode("gbk"))
            if opcode == 0:
                break
        else:
            raise ValueError("MSG script is not terminated")
    return out


def gbk_table() -> list[int]:
    values: list[int] = []
    for n in range(65536):
        raw = bytes([n]) if n < 256 else bytes([n >> 8, n & 255])
        try:
            text = raw.decode("gbk")
        except UnicodeDecodeError:
            text = ""
        values.append(ord(text) if len(text) == 1 and ord(text) < 0x10000 else 0x30FB)
    return values


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("sdb", type=Path)
    ap.add_argument("--pack", type=Path, required=True)
    ap.add_argument("--manifest", type=Path, required=True)
    ap.add_argument("--generated-dir", type=Path, required=True)
    args = ap.parse_args()
    sdb_bytes = args.sdb.read_bytes()
    sdb_sha = sha(sdb_bytes)
    if sdb_sha != EXPECTED_SDB_SHA256:
        raise SystemExit(f"unexpected SDB SHA-256: {sdb_sha}; refusing an unreviewed pack")
    db = sqlite3.connect(f"file:{args.sdb}?mode=ro", uri=True)
    if db.execute("pragma integrity_check").fetchone()[0] != "ok":
        raise SystemExit("SDB integrity check failed")
    info = dict(db.execute("select descr, value from basic_info"))
    if info.get("ver") != 1 or "1.00b" not in info:
        raise SystemExit(f"unexpected patch metadata: {info}")
    rows = sorted(db.execute("select filename, len, data from file_table"), key=lambda r: r[0])
    db.close()
    if len(rows) != 104:
        raise SystemExit(f"expected 104 replacement files, got {len(rows)}")

    entries = {}
    kinds = {"png": 0, "msg": 0, "txt": 0}
    needed_chars = {chr(c) for c in range(32, 127)} | {"\u30fb"}
    for name, declared, data in rows:
        name = name.replace("\\", "/")
        if not isinstance(data, bytes) or declared != len(data):
            raise SystemExit(f"invalid blob length: {name}")
        if not re.fullmatch(r"data/[A-Za-z0-9_./-]+", name) and name not in ("spellCard.txt", "nonstd.txt"):
            raise SystemExit(f"unsafe or unknown path in SDB: {name!r}")
        if ".." in name.split("/"):
            raise SystemExit(f"path traversal in SDB: {name}")
        ext = name.rsplit(".", 1)[-1].lower()
        if ext not in kinds:
            raise SystemExit(f"unexpected file type: {name}")
        kinds[ext] += 1
        if ext == "png":
            if not data.startswith(b"\x89PNG\r\n\x1a\n") or data[12:16] != b"IHDR":
                raise SystemExit(f"invalid PNG: {name}")
        elif ext == "msg":
            if name.startswith("data/"):
                for text in message_strings(data):
                    needed_chars.update(text)
        elif ext == "txt":
            if name.endswith("musiccmt.txt"):
                needed_chars.update(data.decode("gbk"))
            elif name in ("spellCard.txt", "nonstd.txt"):
                # These two translation dictionaries are UTF-8 JSON; the game
                # renders their Chinese values, so include those glyphs.
                for key, value in json.loads(data.decode("utf-8-sig")).items():
                    needed_chars.update(value)
                    needed_chars.update(key)
        entries[name] = data

    if kinds != {"png": 65, "msg": 36, "txt": 3}:
        raise SystemExit(f"unexpected composition: {kinds}")
    needed_chars = {c for c in needed_chars if len(c.encode("gbk", "ignore")) == 2 or ord(c) < 128}
    for c in needed_chars:
        if ord(c) >= 0x10000:
            raise SystemExit(f"non-BMP character cannot be baked: U+{ord(c):X}")
    if "\u30fb" not in needed_chars:
        needed_chars.add("\u30fb")
    for text in LEGACY_CP932_FALLBACKS:
        needed_chars.update(text)

    # A compact runtime lookup: raw cue (little-endian u32), u16 byte length,
    # then GBK bytes. This lets C++ translate CP932 spell-name strings from the
    # unmodified ECL data to the Chinese pack without a JSON parser in the core.
    # Prefer real translations from the fan dictionaries. Only add a
    # CP932->GBK transcoding fallback when the key has no translation at all.
    spell_map: dict[bytes, bytes] = {}
    for filename in ("spellCard.txt", "nonstd.txt"):
        for key, value in json.loads(entries[filename].decode("utf-8-sig")).items():
            try:
                k = key.encode("cp932")
                v = value.encode("gbk")
            except UnicodeEncodeError:
                continue
            if k and v and len(k) < 0x10000 and len(v) < 0x10000:
                spell_map[k] = v
    for text in LEGACY_CP932_FALLBACKS:
        spell_map.setdefault(text.encode("cp932"), text.encode("gbk"))
    spell_entries = sorted(spell_map.items())
    spell_blob = bytearray(b"TH15ZHSP")
    spell_blob += struct.pack("<I", len(spell_entries))
    for k, v in spell_entries:
        spell_blob += struct.pack("<HH", len(k), len(v)) + k + v

    # Byte-level deterministic zip (fixed timestamps; sorted paths).
    args.pack.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(args.pack, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name in sorted(entries):
            zi = zipfile.ZipInfo(name, date_time=(2026, 12, 19, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = 0o644 << 16
            zi.create_system = 3
            z.writestr(zi, entries[name], compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
    pack_sha = sha(args.pack.read_bytes())

    manifest = {
        "format": "th15-i18n-diff-v1",
        "language": "zh-CN",
        "displayName": "简体中文（喵玉汉化组 / THB学园）",
        "baseVersion": "1.00b",
        "sourceSdbSha256": sdb_sha,
        "packSha256": pack_sha,
        "packBytes": args.pack.stat().st_size,
        "entryCount": len(entries),
        "payloadBytes": sum(map(len, entries.values())),
        "composition": kinds,
        "entries": [
            {"path": n, "bytes": len(entries[n]), "sha256": sha(entries[n])}
            for n in sorted(entries)
        ],
    }
    args.manifest.parent.mkdir(parents=True, exist_ok=True)
    args.manifest.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    args.generated_dir.mkdir(parents=True, exist_ok=True)
    values = gbk_table()
    with (args.generated_dir / "gbk_table.inc").open("w", encoding="ascii", newline="\n") as out:
        out.write("// Generated by tools/build_i18n_pack.py - do not edit.\n")
        out.write("static const u16 gbk_map[65536]={\n")
        for i in range(0, 65536, 16):
            out.write(",".join(str(v) for v in values[i : i + 16]) + ",\n")
        out.write("};\n")
    chars = sorted(ord(c) for c in needed_chars)
    with (args.generated_dir / "zh_chars.inc").open("w", encoding="ascii", newline="\n") as out:
        out.write("// Generated by tools/build_i18n_pack.py from zh-CN patch texts.\n")
        out.write("static const u16 zh_chars[]={")
        for i in range(0, len(chars), 16):
            if i:
                out.write(",\n")
            out.write(",".join(str(c) for c in chars[i : i + 16]))
        out.write("};\n")
    with (args.generated_dir / "zh_spellmap.inc").open("w", encoding="ascii", newline="\n") as out:
        out.write("// Generated by tools/build_i18n_pack.py from the zh-CN dictionaries.\n")
        out.write("static const unsigned char zh_spellmap_blob[]={")
        for i in range(0, len(spell_blob), 24):
            if i:
                out.write(",\n")
            out.write(",".join(str(b) for b in spell_blob[i : i + 24]))
        out.write("};\n")
    print(f"pack={args.pack} bytes={args.pack.stat().st_size} sha256={pack_sha}")
    print(f"entries={len(entries)} composition={kinds} payload_bytes={sum(map(len, entries.values()))}")
    print(f"glyphs={len(chars)} spell_map={len(spell_entries)} source_sdb_sha256={sdb_sha}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
