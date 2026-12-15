import io
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from tools import release


class ReleaseTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.folder = self.root / "release" / "1.0.0"
        self.folder.mkdir(parents=True)
        (self.root / "build.gradle").write_text("version = '1.0.0'\n", encoding="utf-8")
        (self.root / "CHANGELOG.md").write_text("## 1.0.0\n\n- First beta\n\n## 0.9.0\n\n- Old\n", encoding="utf-8")
        root_patch = patch.object(release, "ROOT", self.root)
        root_patch.start()
        self.addCleanup(root_patch.stop)
        for loader, version in release.TARGETS:
            data = io.BytesIO()
            with ZipFile(data, "w") as jar:
                metadata = "mods.toml" if loader == "Forge" else "neoforge.mods.toml"
                jar.writestr(f"META-INF/{metadata}", '[[mods]]\nmodId="godwand_anim_compat"\nversion="1.0.0"\n')
            name = f"godwand-animation-compat-{loader.lower()}-{version}-1.0.0.jar"
            original = self.root / f"{loader.lower()}-{version}" / "build" / "libs" / name
            original.parent.mkdir(parents=True)
            original.write_bytes(data.getvalue())
            (self.folder / name).write_bytes(data.getvalue())

    def test_preflight_uses_exact_version_tags_and_required_dependency(self):
        folder, files = release.prepare("1.0.0", "beta")
        self.assertEqual(folder, self.folder)
        self.assertEqual(len(files), 3)
        for item, (loader, version) in zip(files, release.TARGETS, strict=True):
            self.assertEqual(item.metadata["gameVersionNames"], [version, loader, "Client", "Server"])
            self.assertEqual(item.metadata["releaseType"], "beta")
            self.assertEqual(item.metadata["changelog"], "- First beta")
            self.assertEqual(item.metadata["relations"]["projects"], [
                {"slug": "god-wand", "projectID": 1760928, "type": "requiredDependency"}
            ])

    def test_default_preview_needs_no_token_and_does_not_upload(self):
        with patch.object(release, "token", side_effect=AssertionError), \
                patch.object(release, "request", side_effect=AssertionError), patch("sys.stdout", new_callable=io.StringIO):
            release.main([])
        self.assertFalse((self.folder / "curseforge-uploads.json").exists())

    def test_wrong_copy_fails_preflight(self):
        next(self.folder.glob("*.jar")).write_bytes(b"not the distribution jar")
        with self.assertRaisesRegex(ValueError, "does not match"):
            release.prepare("1.0.0", "beta")

    def test_partial_upload_skips_successful_file_when_retried(self):
        folder, files = release.prepare("1.0.0", "beta")
        with patch.object(release, "request", side_effect=[{"id": 101}, release.RejectedUpload("HTTP 403")]), \
                patch("sys.stdout", new_callable=io.StringIO):
            with self.assertRaises(release.RejectedUpload):
                release.upload(folder, files, "secret")
        journal = json.loads((folder / "curseforge-uploads.json").read_text())
        self.assertEqual(journal[files[0].name]["fileId"], 101)
        self.assertNotIn(files[1].name, journal)
        with patch.object(release, "request", side_effect=[{"id": 102}, {"id": 103}]) as api, \
                patch("sys.stdout", new_callable=io.StringIO):
            release.upload(folder, files, "secret")
        self.assertEqual(api.call_count, 2)
        self.assertEqual(api.call_args.args[0], "/projects/1846177/upload-file")

    def test_uncertain_upload_requires_reconciliation_before_any_new_post(self):
        folder, files = release.prepare("1.0.0", "beta")
        with patch.object(release, "request", side_effect=RuntimeError("Request lost")):
            with self.assertRaisesRegex(RuntimeError, "Request lost"):
                release.upload(folder, files, "secret")
        with patch.object(release, "request", side_effect=AssertionError):
            with self.assertRaisesRegex(RuntimeError, "Check CurseForge"):
                release.upload(folder, files, "secret")

    def test_multipart_carries_the_validated_jar_and_json_metadata(self):
        _, files = release.prepare("1.0.0", "beta")
        item = files[0]
        body, content_type = release.multipart(item)
        self.assertIn(b'name="metadata"', body)
        self.assertIn(b'"releaseType": "beta"', body)
        self.assertIn(f'filename="{item.name}"'.encode(), body)
        self.assertIn(item.data, body)
        self.assertTrue(content_type.startswith("multipart/form-data; boundary="))


if __name__ == "__main__":
    unittest.main()
