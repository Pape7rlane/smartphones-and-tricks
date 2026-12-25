"""Migrate legacy spawn points using the server's own loaded entrance tables."""

import json
import os
from pathlib import Path
from tempfile import NamedTemporaryFile


# 4.8.5X's bundled spawn. Coordinates are only valid for this entry.
DEFAULT_SCENE = dict(entry_id=2031301, x=33391, y=192819, z=434130)


def _entry_for_plane(scene, resources, entrances):
    plane = scene.get("plane_id")
    if type(plane) is not int:
        return None
    # The old UI's map_layer was not always the floor suffix. Prefer a match,
    # then the first default for that plane (the parlor car starts on floor 0).
    choices = []
    for row in resources["MapDefaultEntrance"]:
        floor = entrances.get(row.EntranceID)
        if floor and floor.PlaneID == plane and floor.FloorID == row.FloorID:
            choices.append(row)
    if not choices:
        # The passenger cabin has one usable entrance but no MapDefaultEntrance row.
        matches = [key for key, floor in entrances.items() if floor.PlaneID == plane]
        return matches[0] if len(matches) == 1 else None
    layer = scene.get("map_layer", 1)
    return min(choices, key=lambda row: (row.FloorID % 1000 != layer, row.FloorID)).EntranceID


def _write_scene(path, previous, scene):
    # Merge into a fresh copy. The app can edit unrelated fields while the server runs.
    original = path.read_bytes()
    config = json.loads(original)
    if config.get("scene") != previous:
        return False
    config["scene"] = scene
    backup = path.with_name(path.name + ".pre-entry-id.bak")
    if not backup.exists():
        with backup.open("xb") as stream:
            stream.write(original)
    tmp = NamedTemporaryFile("w", dir=path.parent, encoding="utf-8", delete=False)
    tmp_path = Path(tmp.name)
    try:
        with tmp:
            json.dump(config, tmp, ensure_ascii=False, indent=4)
            tmp.flush()
            os.fsync(tmp.fileno())
        if path.read_bytes() != original:
            return False
        os.replace(tmp_path, path)
    finally:
        tmp_path.unlink(missing_ok=True)
    return True


def ensure_scene(config, resources, path=Path("misc/persistent.json")):
    entrances = resources["CustomEntrance"]["CustomEntrance"].EntranceMap
    old = config.get("scene")
    scene = dict(old) if isinstance(old, dict) else {}
    entry = scene.get("entry_id")
    coords_ok = all(type(scene.get(axis)) is int and -(2**31) <= scene[axis] < 2**31
                    for axis in "xyz")
    if coords_ok and type(entry) is int and entry in entrances:
        return entry

    if isinstance(entry, str) and entry.isascii() and entry.isdecimal() and len(entry) <= 10:
        entry = int(entry)
    if type(entry) is not int or entry not in entrances:
        entry = _entry_for_plane(scene, resources, entrances)
    if not coords_ok or entry is None:
        if DEFAULT_SCENE["entry_id"] not in entrances:
            raise ValueError("4.8.5X 默认场景入口不存在，请检查服务端地图资源")
        scene.update(DEFAULT_SCENE)
        scene.pop("plane_id", None)
        scene.pop("map_layer", None)
    else:
        scene["entry_id"] = entry

    # A failed backup or a concurrent edit must not bring down the game read loop.
    config["scene"] = scene
    try:
        saved = _write_scene(path, old, scene)
    except (OSError, ValueError, TypeError) as error:
        print("Scene migration could not save:", type(error).__name__)
        saved = False
    print("Scene entry repaired:", scene["entry_id"], "saved" if saved else "in memory only")
    return scene["entry_id"]
