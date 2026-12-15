"""Install validated addon JARs into local SKlauncher instances."""

from dataclasses import dataclass
import json
from pathlib import Path
import tempfile
import tomllib
from zipfile import BadZipFile, ZipFile


@dataclass(frozen=True)
class Profile:
    id: str
    name: str
    loader: str
    minecraft: str
    mods: Path


def select_profiles(registry, choices, targets):
    if not registry.is_file():
        raise ValueError(f"SKlauncher instances.json was not found at {registry}.")
    document = json.loads(registry.read_text(encoding="utf-8-sig"))
    records = document.get("instances") if isinstance(document, dict) else None
    if not isinstance(records, list) or not isinstance(choices, dict):
        raise ValueError("Invalid SKlauncher instances or profile selection file.")
    selected = []
    for loader, minecraft in targets:
        key = f"{loader.lower()}-{minecraft}"
        candidates = []
        for item in records:
            if not isinstance(item, dict) or item.get("gameType") != loader.lower() or item.get("minecraftVersion") != minecraft:
                continue
            if not isinstance(item.get("id"), str) or not isinstance(item.get("directory"), str):
                continue
            directory = Path(item["directory"])
            if not directory.is_absolute() or not directory.is_dir():
                continue
            candidates.append(Profile(item["id"], item.get("name", item["id"]), loader, minecraft, directory.resolve() / "mods"))
        if key in choices:
            candidates = [profile for profile in candidates if profile.id == choices[key]]
            if len(candidates) != 1:
                raise ValueError(f"Selected SKlauncher profile {choices[key]!r} does not match {key}.")
        if len(candidates) > 1:
            ids = ", ".join(profile.id for profile in candidates)
            raise ValueError(f"Choose a profile for {key} in .sklauncher-profiles.json: {ids}")
        if candidates:
            selected.append(candidates[0])
    if not selected:
        raise ValueError("No installed SKlauncher profiles match the addon targets.")
    for profile in selected:
        if profile.mods.resolve() != profile.mods:
            raise ValueError(f"The mods directory for {profile.name} points outside its normal location.")
    if len({profile.mods for profile in selected}) != len(selected):
        raise ValueError("The selected SKlauncher profiles share a mods directory.")
    return selected


def is_addon_jar(path):
    try:
        with ZipFile(path) as jar:
            for name in ("META-INF/mods.toml", "META-INF/neoforge.mods.toml"):
                if name not in jar.namelist():
                    continue
                mods = tomllib.loads(jar.read(name).decode("utf-8")).get("mods", [])
                if (isinstance(mods, list) and len(mods) == 1 and isinstance(mods[0], dict)
                        and mods[0].get("modId") == "godwand_anim_compat"):
                    return True
    except (OSError, ValueError, BadZipFile):
        pass
    return False


def install(profile, name, data):
    mods = profile.mods
    mods.mkdir(exist_ok=True)
    target = mods / name
    lock = mods.parent / ".godwand-anim-compat-install.lock"
    try:
        lock.touch(exist_ok=False)
    except FileExistsError:
        raise ValueError(f"A copy is already in progress or left a lock at {lock}.") from None
    try:
        existing = [path for path in mods.glob("*.jar") if path.is_file() and is_addon_jar(path)]
        target_exists = target.exists() or target.is_symlink()
        if target_exists and target not in existing:
            raise ValueError(f"The destination already contains a different file: {target}")
        current = target_exists and target.read_bytes() == data
        old = [path for path in existing if path != target or not current]
        if current and not old:
            print(f"{profile.name}: already up to date ({name})")
            return

        staged = None
        moved = []
        try:
            if not current:
                with tempfile.NamedTemporaryFile(dir=mods, prefix=".godwand-anim-compat-", suffix=".tmp", delete=False) as tmp:
                    staged = Path(tmp.name)
                    tmp.write(data)
            if old:
                backup = Path(tempfile.mkdtemp(prefix=".godwand-anim-compat-backup-", dir=mods.parent))
                for path in old:
                    copy = path.replace(backup / path.name)
                    moved.append((copy, path))
            if staged is not None:
                staged.replace(target)
        except OSError:
            for copy, original in reversed(moved):
                copy.replace(original)
            raise
        finally:
            if staged is not None:
                staged.unlink(missing_ok=True)
        print(f"{profile.name}: {target}")
        if moved:
            print(f"  Previous addon files saved in {moved[0][0].parent}")
    finally:
        lock.unlink(missing_ok=True)
