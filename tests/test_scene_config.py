import json
import sys
from pathlib import Path
from tempfile import TemporaryDirectory
from types import SimpleNamespace
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "app/src/main/python"))
from scene_config import DEFAULT_SCENE, ensure_scene


class SceneConfigTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        # Small synthetic resources keep these tests independent of the download.
        entrances = {
            2031301: SimpleNamespace(PlaneID=20313, FloorID=20313001),
            1000201: SimpleNamespace(PlaneID=10002, FloorID=10002001),
            1000001: SimpleNamespace(PlaneID=10000, FloorID=10000000),
        }
        cls.resources = {
            "CustomEntrance": {"CustomEntrance": SimpleNamespace(EntranceMap=entrances)},
            "MapDefaultEntrance": [
                SimpleNamespace(EntranceID=key, FloorID=entrances[key].FloorID)
                for key in (2031301, 1000001)
            ],
        }
        cls.default_scene = dict(entry_id=2031301, x=33391, y=192819, z=434130)

    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.path = Path(tmp.name) / "persistent.json"
        self.backup = self.path.with_name("persistent.json.pre-entry-id.bak")
        self.config = {"scene": dict(plane_id=20313, map_layer=2, x=40748, y=192819, z=439218),
                       "avatar": {"lineup": [1001, 1002]}, "other": {"a": 42}}
        self.path.write_text(json.dumps(self.config))

    def test_missing_entry_preserves_position_and_other_data(self):
        before = self.path.read_bytes()
        expected = json.loads(before)
        expected["scene"]["entry_id"] = 2031301
        self.assertEqual(ensure_scene(self.config, self.resources, self.path), 2031301)
        self.assertEqual(self.backup.read_bytes(), before)
        self.assertEqual(json.loads(self.path.read_bytes()), expected)
        self.assertEqual(self.config, expected)
        with patch("scene_config._write_scene") as write:
            ensure_scene(self.config, self.resources, self.path)
            write.assert_not_called()

    def test_unique_passenger_cabin_entrance_without_default_row(self):
        self.config["scene"].update(plane_id=10002, x=-4785, y=15000, z=57800)
        self.path.write_text(json.dumps(self.config))
        self.assertEqual(ensure_scene(self.config, self.resources, self.path), 1000201)

    def test_floor_zero_and_preserve_first_backup(self):
        self.backup.write_bytes(b"first backup")
        self.config["scene"].update(plane_id=10000, map_layer=1)
        self.path.write_text(json.dumps(self.config))
        self.assertEqual(ensure_scene(self.config, self.resources, self.path), 1000001)
        self.assertEqual(self.backup.read_bytes(), b"first backup")

    def test_invalid_scene_uses_matching_default_coordinates(self):
        self.assertEqual(self.default_scene, DEFAULT_SCENE)
        for scene in [None, {}, {"entry_id": 2031301, "x": None},
                      dict(plane_id=20572, entry_id=-1, x=1, y=2, z=3)]:
            config = {"scene": scene}
            self.path.write_text(json.dumps(config))
            ensure_scene(config, self.resources, self.path)
            self.assertEqual(config["scene"], self.default_scene)

    def test_valid_game_entry_takes_priority_over_legacy_plane(self):
        self.config["scene"]["entry_id"] = 1000001
        self.path.write_text(json.dumps(self.config))
        before = self.path.read_bytes()
        self.assertEqual(ensure_scene(self.config, self.resources, self.path), 1000001)
        self.assertEqual(self.path.read_bytes(), before)
        self.assertFalse(self.backup.exists())

    def test_concurrent_edits_are_not_lost(self):
        latest = json.loads(self.path.read_bytes())
        latest["avatar"]["lineup"] = [1010]
        self.path.write_text(json.dumps(latest))
        ensure_scene(self.config, self.resources, self.path)
        self.assertEqual(json.loads(self.path.read_bytes())["avatar"], latest["avatar"])
        latest["scene"] = self.default_scene
        self.path.write_text(json.dumps(latest))
        self.config["scene"].pop("entry_id")
        ensure_scene(self.config, self.resources, self.path)
        self.assertEqual(json.loads(self.path.read_bytes()), latest)

    def test_write_failure_keeps_original_and_repairs_in_memory(self):
        before = self.path.read_bytes()
        with patch("scene_config.os.replace", side_effect=OSError):
            ensure_scene(self.config, self.resources, self.path)
        self.assertEqual(self.path.read_bytes(), before)
        self.assertEqual(self.config["scene"]["entry_id"], 2031301)
        self.assertEqual(set(self.path.parent.iterdir()), {self.path, self.backup})
