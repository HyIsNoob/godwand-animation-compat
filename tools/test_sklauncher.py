import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from tools import sklauncher


class SKlauncherTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.registry = self.root / "instances.json"

    def profile(self, name, loader="forge", version="1.20.1"):
        folder = self.root / name
        (folder / "mods").mkdir(parents=True)
        return {"id": name, "name": name, "gameType": loader, "minecraftVersion": version, "directory": str(folder)}

    def profiles(self, records, choices=None):
        self.registry.write_text(json.dumps({"instances": records}), encoding="utf-8")
        return sklauncher.select_profiles(self.registry, choices or {}, (("Forge", "1.20.1"), ("NeoForge", "1.21.1")))

    def test_requires_a_choice_between_two_matching_profiles(self):
        first = self.profile("forge-a")
        second = self.profile("forge-b")
        neo = self.profile("neo", "neoforge", "1.21.1")
        with self.assertRaisesRegex(ValueError, "forge-a.*forge-b"):
            self.profiles([first, second, neo])
        result = self.profiles([first, second, neo], {"forge-1.20.1": "forge-b"})
        self.assertEqual([item.id for item in result], ["forge-b", "neo"])

    def test_cannot_select_a_profile_for_the_wrong_loader(self):
        fabric = self.profile("fabric", "fabric")
        with self.assertRaisesRegex(ValueError, "does not match"):
            self.profiles([fabric], {"forge-1.20.1": "fabric"})

    def make_jar(self, path, mod_id):
        with ZipFile(path, "w") as jar:
            jar.writestr("META-INF/mods.toml", f'[[mods]]\nmodId="{mod_id}"\n')
        return path.read_bytes()

    def test_updates_addon_leaving_god_wand_and_disabled_mods_alone(self):
        profile, = self.profiles([self.profile("active")])
        old = profile.mods / "old-renamed.jar"
        old_data = self.make_jar(old, "godwand_anim_compat")
        base = profile.mods / "godwand.jar"
        base_data = self.make_jar(base, "godwand")
        disabled = profile.mods / "older.jar.disabled"
        disabled_data = self.make_jar(disabled, "godwand_anim_compat")
        current = "godwand-animation-compat-forge-1.20.1-1.0.1.jar"
        new_data = self.make_jar(self.root / "new.jar", "godwand_anim_compat")

        sklauncher.install(profile, current, new_data)
        sklauncher.install(profile, current, new_data)

        self.assertEqual((profile.mods / current).read_bytes(), new_data)
        self.assertEqual(base.read_bytes(), base_data)
        self.assertEqual(disabled.read_bytes(), disabled_data)
        self.assertFalse(old.exists())
        backups = list(profile.mods.parent.glob(".godwand-anim-compat-backup-*/old-renamed.jar"))
        self.assertEqual([p.read_bytes() for p in backups], [old_data])

    def test_failed_final_copy_restores_the_previous_addon(self):
        profile, = self.profiles([self.profile("active")])
        old = profile.mods / "old.jar"
        old_data = self.make_jar(old, "godwand_anim_compat")
        current = "new.jar"
        new_data = self.make_jar(self.root / current, "godwand_anim_compat")
        replace = Path.replace

        def fail_publish(path, target):
            if target == profile.mods / current:
                raise PermissionError("destination locked")
            return replace(path, target)

        with patch.object(Path, "replace", fail_publish):
            with self.assertRaisesRegex(PermissionError, "destination locked"):
                sklauncher.install(profile, current, new_data)
        self.assertEqual(old.read_bytes(), old_data)
        self.assertFalse((profile.mods / current).exists())


if __name__ == "__main__":
    unittest.main()
