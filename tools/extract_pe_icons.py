#!/usr/bin/env python3
"""Extract RT_GROUP_ICON / RT_ICON resources from a PE file into .ico files.

Standard library only; this reads the supplied executable as data and never
runs it. Used to recover the official TH15 application icon from th15.exe.
"""
from __future__ import annotations

import argparse
import struct
from pathlib import Path


class PE:
    def __init__(self, data: bytes) -> None:
        self.data = data
        if data[:2] != b"MZ":
            raise ValueError("not an MZ executable")
        pe = struct.unpack_from("<I", data, 0x3C)[0]
        if data[pe : pe + 4] != b"PE\0\0":
            raise ValueError("missing PE signature")
        coff = pe + 4
        machine, sections, _, _, _, opt_size, _ = struct.unpack_from("<HHIIIHH", data, coff)
        if machine not in (0x14C, 0x8664):
            raise ValueError(f"unsupported PE machine {machine:#x}")
        opt = coff + 20
        magic = struct.unpack_from("<H", data, opt)[0]
        if magic not in (0x10B, 0x20B):
            raise ValueError(f"unsupported optional header {magic:#x}")
        dirs_off = opt + (96 if magic == 0x10B else 112)
        rsrc_rva, rsrc_size = struct.unpack_from("<II", data, dirs_off + 2 * 8)
        if not rsrc_rva or not rsrc_size:
            raise ValueError("PE has no resource directory")
        self.sections = []
        sec = opt + opt_size
        for i in range(sections):
            name = data[sec + i * 40 : sec + i * 40 + 8].split(b"\0", 1)[0]
            vsize, va, raw_size, raw_ptr = struct.unpack_from("<IIII", data, sec + i * 40 + 8)
            self.sections.append((va, max(vsize, raw_size), raw_ptr, raw_size, name))
        self.rsrc = self.offset(rsrc_rva)

    def offset(self, rva: int) -> int:
        for va, span, raw, raw_size, _ in self.sections:
            if va <= rva < va + span:
                delta = rva - va
                if delta >= raw_size:
                    raise ValueError(f"RVA {rva:#x} points to zero-filled section tail")
                return raw + delta
        raise ValueError(f"RVA {rva:#x} is outside all sections")

    def resources(self) -> dict[tuple, bytes]:
        result: dict[tuple, bytes] = {}

        def walk(relative: int, path: tuple) -> None:
            off = self.rsrc + relative
            named, ids = struct.unpack_from("<HH", self.data, off + 12)
            for i in range(named + ids):
                name, target = struct.unpack_from("<II", self.data, off + 16 + i * 8)
                if name & 0x80000000:
                    p = self.rsrc + (name & 0x7FFFFFFF)
                    length = struct.unpack_from("<H", self.data, p)[0]
                    key: object = self.data[p + 2 : p + 2 + length * 2].decode("utf-16le", "replace")
                else:
                    key = name & 0xFFFF
                if target & 0x80000000:
                    walk(target & 0x7FFFFFFF, path + (key,))
                else:
                    data_off = self.rsrc + target
                    rva, size, _, _ = struct.unpack_from("<IIII", self.data, data_off)
                    result[path + (key,)] = self.data[self.offset(rva) : self.offset(rva) + size]

        walk(0, ())
        return result


def make_ico(icons: dict[int, bytes], group: bytes) -> bytes:
    reserved, typ, count = struct.unpack_from("<HHH", group, 0)
    if reserved != 0 or typ != 1 or not 0 < count <= 64:
        raise ValueError("invalid RT_GROUP_ICON header")
    entries = []
    images = []
    for i in range(count):
        w, h, colors, res, planes, bits, size, icon_id = struct.unpack_from("<BBBBHHIH", group, 6 + i * 14)
        image = icons[icon_id]
        if len(image) != size:
            raise ValueError(f"icon id {icon_id}: directory says {size}, resource has {len(image)}")
        entries.append(struct.pack("<BBBBHHII", w, h, colors, res, planes, bits, len(image), 0))
        images.append(image)
    header_size = 6 + 16 * count
    cursor = header_size
    directory = bytearray(struct.pack("<HHH", 0, 1, count))
    for entry, image in zip(entries, images):
        directory += entry[:8] + struct.pack("<II", len(image), cursor)
        cursor += len(image)
    return bytes(directory) + b"".join(images)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("executable", type=Path)
    ap.add_argument("--out", type=Path, required=True, help="output directory")
    args = ap.parse_args()
    pe = PE(args.executable.read_bytes())
    resources = pe.resources()
    icons: dict[int, bytes] = {}
    for path, blob in resources.items():
        if path and path[0] == 3:
            # Resource path is (RT_ICON, resource id, language id).
            icon_id = path[1] if len(path) > 1 and isinstance(path[1], int) else None
            if isinstance(icon_id, int):
                # Prefer the first language encountered for a given icon id.
                icons.setdefault(icon_id, blob)
    groups = [(path, blob) for path, blob in resources.items() if path and path[0] == 14]
    if not icons or not groups:
        raise SystemExit("no icon resources found")
    args.out.mkdir(parents=True, exist_ok=True)
    for path, group in groups:
        label = str(path[1]) if len(path) > 1 else "default"
        target = args.out / f"{args.executable.name}.group_{label}.ico"
        target.write_bytes(make_ico(icons, group))
        print(f"{target} <- group {path}, icons={len(icons)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
