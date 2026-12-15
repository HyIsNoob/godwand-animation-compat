"""Build, preview or upload the current God Wand Animation & Camera Compat release."""

import argparse
from dataclasses import dataclass
import hashlib
import io
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tomllib
import urllib.error
import urllib.request
import uuid
import zipfile

ROOT = Path(__file__).resolve().parents[1]
API = "https://minecraft.curseforge.com/api"
PROJECT_ID = 1846177
TARGETS = (("Forge", "1.20.1"), ("NeoForge", "1.21.1"), ("NeoForge", "26.3"))


@dataclass(frozen=True)
class Artifact:
    name: str
    data: bytes
    sha256: str
    metadata: dict


def token():
    value = os.environ.get("CURSEFORGE_TOKEN", "").strip()
    if value:
        return value
    env_file = ROOT / ".env"
    if env_file.is_file():
        for line in env_file.read_text(encoding="utf-8-sig").splitlines():
            name, sep, value = line.partition("=")
            if sep and name.strip() == "CURSEFORGE_TOKEN" and value.strip():
                return value.strip().strip("\"'")
    raise ValueError("Set CURSEFORGE_TOKEN in the environment or the repository's .env file.")


def current_version():
    source = (ROOT / "build.gradle").read_text(encoding="utf-8")
    match = re.search(r"(?m)^version[ \t]*=[ \t]*(['\"])([0-9][0-9A-Za-z.+-]*)\1[ \t]*$", source)
    if not match:
        raise ValueError("Cannot read the addon version from build.gradle.")
    return match[2]


def changelog(version):
    text = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    heading = re.search(r"(?m)^## " + re.escape(version) + r"[ \t]*$", text)
    body = re.split(r"(?m)^## ", text[heading.end():], maxsplit=1)[0].strip() if heading else ""
    if not body:
        raise ValueError(f"Add release notes under '## {version}' in CHANGELOG.md.")
    return body.replace("](README.md)", "](https://github.com/HyIsNoob/godwand-animation-compat#readme)")


def read_artifact(version, loader, minecraft):
    module = f"{loader.lower()}-{minecraft}"
    name = f"godwand-animation-compat-{module}-{version}.jar"
    path = ROOT / "release" / version / name
    source = ROOT / module / "build" / "libs" / name
    if not path.is_file() or not source.is_file():
        raise ValueError(f"Missing build output for {name}. Run release.bat --build --dry-run first.")
    data = path.read_bytes()
    if data != source.read_bytes():
        raise ValueError(f"{name} does not match the distribution JAR in {module}/build/libs. Rebuild first.")
    with zipfile.ZipFile(io.BytesIO(data)) as jar:
        descriptor = "mods.toml" if loader == "Forge" else "neoforge.mods.toml"
        metadata_path = f"META-INF/{descriptor}"
        if jar.testzip() is not None or jar.namelist().count(metadata_path) != 1:
            raise ValueError(f"Invalid JAR or missing loader metadata in {name}.")
        mods = tomllib.loads(jar.read(metadata_path).decode("utf-8")).get("mods", [])
        if not any(mod.get("modId") == "godwand_anim_compat" and mod.get("version") == version for mod in mods):
            raise ValueError(f"Unexpected addon ID or version in {name}.")
    return name, data


def prepare(version, release_type):
    notes = changelog(version)
    artifacts = []
    for loader, minecraft in TARGETS:
        name, data = read_artifact(version, loader, minecraft)
        metadata = {
            "displayName": f"God Wand Animation & Camera Compat {version} - {loader} {minecraft}",
            "gameVersionNames": [minecraft, loader, "Client", "Server"],
            "releaseType": release_type,
            "changelogType": "markdown",
            "changelog": notes,
            "relations": {"projects": [
                {"slug": "god-wand", "projectID": 1760928, "type": "requiredDependency"}
            ]},
        }
        artifacts.append(Artifact(name, data, hashlib.sha256(data).hexdigest(), metadata))
    return ROOT / "release" / version, artifacts


def install_sklauncher(version):
    if __package__:
        from . import sklauncher
    else:
        import sklauncher

    appdata = os.environ.get("APPDATA")
    if not appdata:
        raise ValueError("This SKlauncher installer expects the Windows APPDATA directory.")
    choices_path = ROOT / ".sklauncher-profiles.json"
    choices = json.loads(choices_path.read_text(encoding="utf-8-sig")) if choices_path.is_file() else {}
    registry = Path(appdata) / ".sklauncher" / "instances.json"
    profiles = sklauncher.select_profiles(registry, choices, TARGETS)
    plan = [(profile, *read_artifact(version, profile.loader, profile.minecraft)) for profile in profiles]
    for profile, name, data in plan:
        sklauncher.install(profile, name, data)


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


class RejectedUpload(RuntimeError):
    """The server explicitly rejected the POST before accepting a file."""


def request(route, secret, data=None, content_type=None):
    headers = {"X-Api-Token": secret, "User-Agent": "GodWandAnimationCompat-Release/1.0"}
    if content_type:
        headers["Content-Type"] = content_type
    req = urllib.request.Request(API + route, data=data, headers=headers)
    try:
        with urllib.request.build_opener(NoRedirect).open(req, timeout=90) as response:
            return json.load(response)
    except urllib.error.HTTPError as error:
        detail = "Request rejected"
        try:
            payload = json.loads(error.read(16384))
            if isinstance(payload, dict):
                detail = str(payload.get("errorMessage", detail))
        except (OSError, ValueError):
            pass
        message = f"CurseForge HTTP {error.code}. " + " ".join(detail.replace(secret, "[redacted]").split())[:300]
        if data is not None and error.code in {400, 401, 403, 404, 413, 415, 422, 429}:
            raise RejectedUpload(message) from None
        raise RuntimeError(message) from None
    except (OSError, ValueError):
        raise RuntimeError("CurseForge request did not complete. Check CurseForge before retrying an upload.") from None


def game_tags(secret):
    versions = request("/game/versions", secret)
    if not isinstance(versions, list) or not versions:
        raise RuntimeError("CurseForge returned no game version tags.")
    return {item["name"] for item in versions if isinstance(item, dict) and isinstance(item.get("name"), str)}


def multipart(artifact):
    boundary = "GodWandCompat" + uuid.uuid4().hex
    start = (f'--{boundary}\r\nContent-Disposition: form-data; name="metadata"\r\n'
             'Content-Type: application/json\r\n\r\n').encode()
    file_header = (f'\r\n--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{artifact.name}"\r\n'
                   'Content-Type: application/java-archive\r\n\r\n').encode()
    body = start + json.dumps(artifact.metadata).encode() + file_header + artifact.data + f"\r\n--{boundary}--\r\n".encode()
    return body, f"multipart/form-data; boundary={boundary}"


def save_receipt(path, receipts):
    temporary = path.with_suffix(".tmp")
    temporary.write_text(json.dumps(receipts, indent=2) + "\n", encoding="utf-8")
    temporary.replace(path)


def upload(directory, artifacts, secret):
    journal = directory / "curseforge-uploads.json"
    lock = directory / "curseforge-upload.lock"
    try:
        with lock.open("x", encoding="utf-8") as handle:
            handle.write(f"{os.getpid()}\n")
    except FileExistsError:
        raise RuntimeError(f"An upload lock already exists at {lock}. Check the running process and receipt first.") from None
    try:
        receipts = json.loads(journal.read_text(encoding="utf-8")) if journal.is_file() else {}
        if not isinstance(receipts, dict):
            raise ValueError(f"Invalid receipt file: {journal}")
        for artifact in artifacts:
            if artifact.name not in receipts:
                continue
            entry = receipts[artifact.name]
            if not isinstance(entry, dict) or type(entry.get("fileId")) is not int or entry["fileId"] <= 0:
                raise RuntimeError(f"Unconfirmed upload for {artifact.name}. Check CurseForge and reconcile {journal} first.")
            if entry.get("sha256") != artifact.sha256 or entry.get("releaseType") != artifact.metadata["releaseType"]:
                raise ValueError(f"{artifact.name} already has a receipt for a different checksum or release type.")

        for artifact in artifacts:
            if artifact.name in receipts:
                print(f"Already uploaded {artifact.name} (file {receipts[artifact.name]['fileId']})")
                continue
            body, content_type = multipart(artifact)
            entry = {"sha256": artifact.sha256, "releaseType": artifact.metadata["releaseType"], "fileId": None}
            receipts[artifact.name] = entry
            save_receipt(journal, receipts)
            try:
                result = request(f"/projects/{PROJECT_ID}/upload-file", secret, body, content_type)
            except RejectedUpload:
                del receipts[artifact.name]
                save_receipt(journal, receipts)
                raise
            file_id = result.get("id") if isinstance(result, dict) else None
            if type(file_id) is not int or file_id <= 0:
                raise RuntimeError(f"No file ID returned for {artifact.name}. Check CurseForge before retrying.")
            entry["fileId"] = file_id
            save_receipt(journal, receipts)
            print(f"CurseForge accepted {artifact.name} (file {file_id})")
    finally:
        lock.unlink()


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    action = parser.add_mutually_exclusive_group()
    action.add_argument("--dry-run", action="store_true", help="Preview without calling CurseForge (default)")
    action.add_argument("--check-token", action="store_true", help="Check API read access without uploading")
    action.add_argument("--upload", action="store_true", help="Submit the selected files to CurseForge")
    action.add_argument("--install-sklauncher", action="store_true", help="Copy the current JARs to matching SKlauncher instances")
    parser.add_argument("--build", action="store_true", help="Build and test all targets before preparing the files")
    parser.add_argument("--release-type", choices=("alpha", "beta", "release"), default="beta")
    args = parser.parse_args(argv)
    if args.check_token:
        print(f"CurseForge API read succeeded ({len(game_tags(token()))} tags).")
        return
    secret = token() if args.upload else None
    if args.build:
        wrapper = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
        subprocess.run([str(wrapper), "test", "build", "--no-daemon", "--max-workers=1", "--console=plain"],
                       cwd=ROOT, check=True)

    version = current_version()
    if args.install_sklauncher:
        install_sklauncher(version)
        return
    directory, artifacts = prepare(version, args.release_type)
    print(f"God Wand Animation & Camera Compat {version} | CurseForge project {PROJECT_ID} | {args.release_type}")
    for artifact in artifacts:
        print(f"  {artifact.name} | {', '.join(artifact.metadata['gameVersionNames'])} | SHA-256 {artifact.sha256}")
    print(f"Required dependency: God Wand (1760928)\n\n{artifacts[0].metadata['changelog']}")
    if not args.upload:
        print("Preview complete. No CurseForge requests were sent.")
        return
    missing = {tag for artifact in artifacts for tag in artifact.metadata["gameVersionNames"]} - game_tags(secret)
    if missing:
        raise ValueError("CurseForge does not recognize these version tags: " + ", ".join(sorted(missing)))
    upload(directory, artifacts, secret)


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, RuntimeError, subprocess.CalledProcessError, zipfile.BadZipFile) as error:
        sys.exit(f"Release stopped: {error}")
