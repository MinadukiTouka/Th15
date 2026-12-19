#!/usr/bin/env python3
"""Offline audit of the generated Chinese encoding artifacts (no Android/adb).

Checks the byte-level assumptions of the runtime:
  SDB/MSG GBK bytes -> gbk_map[raw16] -> Unicode BMP -> zh_chars glyph record.
Also checks that SDB translations take priority over legacy CP932 fallbacks.
"""
from __future__ import annotations

import argparse
import json
import re
import sqlite3
import struct
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from build_i18n_pack import LEGACY_CP932_FALLBACKS, message_strings


def int_array(path: Path, name: str) -> list[int]:
    text = path.read_text(encoding="ascii")
    body = text[text.index(name) + len(name) :]
    body = body[body.index("{") + 1 : body.index("}")]
    return [int(x) for x in re.findall(r"\d+", body)]


def spell_table(path: Path) -> dict[bytes, bytes]:
    blob = bytes(int_array(path, "zh_spellmap_blob"))
    if blob[:8] != b"TH15ZHSP":
        raise AssertionError("bad spell map magic")
    count = struct.unpack_from("<I", blob, 8)[0]
    at = 12
    table = {}
    for _ in range(count):
        kn, vn = struct.unpack_from("<HH", blob, at)
        at += 4
        key, value = blob[at : at + kn], blob[at + kn : at + kn + vn]
        at += kn + vn
        if key in table:
            raise AssertionError("duplicate dictionary key")
        table[key] = value
    if at != len(blob):
        raise AssertionError("dictionary trailing bytes")
    return table


def main() -> int:
    root = Path(__file__).resolve().parent.parent
    generated = root / "th15-port/android-host/generated"
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--sdb", type=Path, default=None)
    ap.add_argument("--ecl-titles", type=Path, default=None)
    args = ap.parse_args()

    gb = int_array(generated / "gbk_table.inc", "gbk_map")
    zh = set(int_array(generated / "zh_chars.inc", "zh_chars"))
    dictionary = spell_table(generated / "zh_spellmap.inc")
    assert len(gb) == 65536
    for n, actual in enumerate(gb):
        raw = bytes([n]) if n < 256 else bytes([n >> 8, n & 255])
        try:
            decoded = raw.decode("gbk")
        except UnicodeDecodeError:
            decoded = ""
        expected = ord(decoded) if len(decoded) == 1 and ord(decoded) < 0x10000 else 0x30FB
        assert actual == expected, (n, actual, expected)
    print("PASS gbk_map: 65536/65536 entries match Python GBK codec")
    assert all(c in zh for c in range(32, 127)) and 0x30FB in zh

    def assert_glyph_text(text: str) -> int:
        for ch in text:
            raw = ch.encode("gbk")
            code = raw[0] if len(raw) == 1 else raw[0] << 8 | raw[1]
            assert gb[code] == ord(ch), (ch, raw.hex(), gb[code])
            assert ord(ch) in zh, (ch, hex(ord(ch)))
        return len(text)

    for text in LEGACY_CP932_FALLBACKS:
        assert text.encode("cp932") in dictionary, text
        assert_glyph_text(dictionary[text.encode("cp932")].decode("gbk"))
    assert_glyph_text("０１２３４５６７８９　？")
    print(f"PASS {len(LEGACY_CP932_FALLBACKS)} legacy CP932 strings have GBK keys")
    print(f"INFO zh_chars={len(zh)} unique CP932->GBK dictionary keys={len(dictionary)}")

    if args.sdb:
        db = sqlite3.connect(f"file:{args.sdb}?mode=ro", uri=True)
        rows = dict(db.execute("select filename, data from file_table").fetchall())
        db.close()
        texts: list[str] = []
        for name, data in rows.items():
            norm = name.replace("\\", "/")
            if norm.startswith("data/") and norm.endswith(".msg"):
                texts.extend(message_strings(data))
            elif norm == "data/musiccmt.txt":
                texts.extend(data.decode("gbk").splitlines())
            elif norm in ("spellCard.txt", "nonstd.txt"):
                for key, value in json.loads(data.decode("utf-8-sig")).items():
                    # Fan translations must win over our transcoding fallback.
                    k, v = key.encode("cp932"), value.encode("gbk")
                    assert dictionary.get(k) == v, ("SDB translation not preferred", key)
                    texts.append(value)
        texts.extend(v.decode("gbk") for v in dictionary.values())
        total = sum(assert_glyph_text(t) for t in texts)
        print(f"PASS {total} display characters across {len(texts)} SDB/dictionary strings -> glyph coverage")

    if args.ecl_titles and args.ecl_titles.is_file():
        titles = [bytes.fromhex(line.split("\t")[1]) for line in args.ecl_titles.read_text(encoding="ascii").splitlines()]
        missing = [t.decode("cp932") for t in titles if t not in dictionary]
        assert not missing, missing
        for title in titles:
            assert_glyph_text(dictionary[title].decode("gbk"))
        translated = sum(1 for t in titles if dictionary[t] != t.decode("cp932").encode("gbk"))
        print(f"PASS all {len(titles)} real ECL spell titles covered ({translated} translated; rest readable Japanese fallback)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
