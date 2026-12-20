#!/usr/bin/env python3
"""Re-identify a project made from NNKs Project Template.

Reads the current identity from <root>/.claude/skills/setup-new-project/identity.json, replaces it with the new
values everywhere it appears, moves the product folder and Kotlin package
directories, then writes the new identity back.

After the new project builds, run once more with --finalize to delete the
setup skill from the new project (it is not needed after setup):
  python3 setup_project.py --root <project-root> --finalize

Usage (run from anywhere):
  python3 setup_project.py --root <project-root> \
      --gradle-name MyApp --display-name "My App" \
      --application-id com.example.myapp [--package com.example.myapp] \
      [--product my-app] [--theme MyApp] [--min-sdk 24] [--base-url https://api.example.com/] \
      [--fresh-git] [--dry-run]
  python3 setup_project.py --root <project-root> --finalize

Everything not passed keeps its current value, except: --package defaults to
--application-id, and --display-name, --product (lowercased) and --theme
default from --gradle-name.
"""
import argparse
import json
import re
import shutil
import subprocess
import sys
from pathlib import Path

IDENTITY_REL = Path(".claude/skills/setup-new-project/identity.json")
TEXT_SUFFIXES = {".kt", ".kts", ".xml", ".keep", ".pro", ".md", ".properties", ".toml", ".json"}
SKIP_DIRS = {"build", ".gradle", ".kotlin", ".idea", ".git", ".claude"}

PACKAGE_RE = re.compile(r"^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$")
GRADLE_NAME_RE = re.compile(r"^[A-Za-z][A-Za-z0-9_-]*$")
MODULE_RE = re.compile(r"^[a-z][a-z0-9-]*$")
THEME_RE = re.compile(r"^[A-Z][A-Za-z0-9]*$")
KOTLIN_KEYWORDS = {"as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in",
                   "interface", "is", "null", "object", "package", "return", "super", "this", "throw",
                   "true", "try", "typealias", "typeof", "val", "var", "when", "while"}


def fail(msg):
    print(f"error: {msg}", file=sys.stderr)
    sys.exit(1)


def validate(new):
    if not GRADLE_NAME_RE.match(new["gradleName"]):
        fail("gradle name: letters, digits, '-' or '_', starting with a letter, no spaces "
             "(spaces disable Gradle's type-safe project accessors)")
    for key in ("applicationId", "packageName"):
        value = new[key]
        if not PACKAGE_RE.match(value):
            fail(f"{key} '{value}': lowercase dot-separated segments, at least two, e.g. com.example.app")
        bad = [s for s in value.split(".") if s in KOTLIN_KEYWORDS]
        if bad:
            fail(f"{key} '{value}' uses Kotlin keyword(s) {bad} as a segment")
    if not MODULE_RE.match(new["productModule"]):
        fail("product module: lowercase kebab-case, e.g. 'my-app'")
    if not THEME_RE.match(new["themeName"]):
        fail("theme name: PascalCase letters/digits, e.g. 'MyApp'")
    if not (21 <= int(new["minSdk"]) <= 37):
        fail("min SDK must be between 21 and 37")
    if not new["displayName"].strip():
        fail("display name must not be empty")


def text_files(root):
    for f in root.rglob("*"):
        rel = f.relative_to(root)
        if f.is_file() and f.suffix in TEXT_SUFFIXES and not (set(rel.parts) & SKIP_DIRS):
            yield f


def xml_escape(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "\\'")


TEMPLATE_GRADLE_NAME = "NNKsProjectTemplate"


def finalize(root):
    """Remove the setup skill from a project that has been set up."""
    skill = root / ".claude/skills/setup-new-project"
    identity = root / IDENTITY_REL
    if not identity.exists():
        fail(f"{identity} not found; already finalized, or not made from the template")
    if root.name == TEMPLATE_GRADLE_NAME or \
            json.loads(identity.read_text())["gradleName"] == TEMPLATE_GRADLE_NAME:
        fail("this is the template itself (or a copy that was never set up); refusing to delete "
             "its setup skill")

    shutil.rmtree(skill)
    for d in (root / ".claude/skills", root / ".claude"):
        if d.exists() and not any(p for p in d.iterdir() if p.name != ".DS_Store"):
            shutil.rmtree(d)

    claude_md = root / "CLAUDE.md"
    if claude_md.exists():
        lines = [l for l in claude_md.read_text().splitlines(keepends=True)
                 if "setup-new-project" not in l]
        claude_md.write_text("".join(lines))
    print(f"Removed the setup skill from {root}.")


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--root", required=True)
    ap.add_argument("--gradle-name")
    ap.add_argument("--display-name")
    ap.add_argument("--application-id")
    ap.add_argument("--package")
    ap.add_argument("--product")
    ap.add_argument("--theme")
    ap.add_argument("--min-sdk", type=int)
    ap.add_argument("--base-url")
    ap.add_argument("--fresh-git", action="store_true", help="delete .git and run git init")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--finalize", action="store_true",
                    help="after a successful setup and build: delete the setup skill from the project")
    a = ap.parse_args()

    root = Path(a.root).resolve()
    if not (root / "settings.gradle.kts").exists():
        fail(f"{root} is not a Gradle project root")
    if a.finalize:
        finalize(root)
        return
    identity = root / IDENTITY_REL
    if not identity.exists():
        fail(f"{identity} not found; is this a project made from NNKs Project Template?")
    old = json.loads(identity.read_text())

    new = dict(old)
    if a.gradle_name:
        new["gradleName"] = a.gradle_name
        new["displayName"] = a.gradle_name
        new["productModule"] = a.gradle_name.lower().replace("_", "-")
        new["themeName"] = re.sub(r"[^A-Za-z0-9]", "", a.gradle_name[:1].upper() + a.gradle_name[1:])
    if a.display_name:
        new["displayName"] = a.display_name
    if a.application_id:
        new["applicationId"] = a.application_id
        new["packageName"] = a.application_id
    if a.package:
        new["packageName"] = a.package
    if a.product:
        new["productModule"] = a.product
    if a.theme:
        new["themeName"] = a.theme
    if a.min_sdk:
        new["minSdk"] = a.min_sdk
    if a.base_url:
        new["baseUrl"] = a.base_url
    validate(new)

    print("Identity change:")
    for k in old:
        mark = "  " if old[k] == new[k] else "->"
        print(f"  {k:14} {old[k]!s:28} {mark} {new[k]}")
    if a.dry_run:
        print("\n(dry run: nothing changed)")
        return

    product_old = root / "product" / old["productModule"]
    if not product_old.exists():
        fail(f"expected {product_old}; identity.json is out of sync with the project")
    app = product_old / "app"

    # 1. Targeted edits (order matters: specific patterns before the generic package replace).
    def edit(path, pattern, repl, count_required=True):
        s = path.read_text()
        n, k = re.subn(pattern, repl, s)
        if count_required and k == 0:
            fail(f"pattern {pattern!r} not found in {path.relative_to(root)}")
        path.write_text(n)

    q = re.escape
    edit(root / "settings.gradle.kts", rf'rootProject\.name = "{q(old["gradleName"])}"',
         f'rootProject.name = "{new["gradleName"]}"')
    edit(root / "settings.gradle.kts", rf'product\("{q(old["productModule"])}"\)',
         f'product("{new["productModule"]}")')
    edit(app / "build.gradle.kts", rf'applicationId = "{q(old["applicationId"])}"',
         f'applicationId = "{new["applicationId"]}"')
    edit(app / "build.gradle.kts", rf'namespace = "{q(old["packageName"])}"',
         f'namespace = "{new["packageName"]}"')
    test = next((app / "src/androidTest").rglob("ExampleInstrumentedTest.kt"), None)
    if test:
        edit(test, rf'assertEquals\("{q(old["applicationId"])}", appContext\.packageName\)',
             f'assertEquals("{new["applicationId"]}", appContext.packageName)', count_required=False)
    edit(app / "src/main/res/values/strings.xml", r'<string name="app_name">.*?</string>',
         f'<string name="app_name">{xml_escape(new["displayName"])}</string>')
    release_wf = root / ".github/workflows/release.yml"
    if release_wf.exists():
        edit(release_wf, rf'APPLICATION_ID: {q(old["applicationId"])}\b',
             f'APPLICATION_ID: {new["applicationId"]}', count_required=False)
    config = root / "build-logic/convention/src/main/kotlin/ProjectConfig.kt"
    edit(config, r"const val MIN_SDK = \d+", f"const val MIN_SDK = {new['minSdk']}")
    edit(config, r'const val BASE_URL = ".*?"', f'const val BASE_URL = "{new["baseUrl"]}"')

    # 2. Generic replacements inside the product app (package, theme names).
    # (old, new, lookbehind): packages must not match inside a longer dotted name;
    # theme identifiers may follow a "." (imports) but not a word character.
    reps = [
        (f'{old["themeName"]}Theme', f'{new["themeName"]}Theme', r"(?<!\w)"),
        (f'Theme.{old["themeName"]}', f'Theme.{new["themeName"]}', r"(?<!\w)"),
        (old["packageName"], new["packageName"], r"(?<![\w.])"),
    ]
    for f in text_files(app):
        s = f.read_text()
        n = s
        for x, y, behind in reps:
            n = re.sub(rf"{behind}{q(x)}(?!\w)", y, n)
        if n != s:
            f.write_text(n)

    # 3. README title and display-name mentions across the repo.
    for f in text_files(root):
        s = f.read_text()
        n = s.replace(old["displayName"], new["displayName"])
        if n != s:
            f.write_text(n)

    # 3b. README: on first setup turn the template README into a project README.
    readme = root / "README.md"
    if readme.exists():
        s = readme.read_text()
        s = s.replace(f"product/{old['productModule']}/app/", f"product/{new['productModule']}/app/")
        if "## Start a new project" in s and "## Structure" in s:
            s = (f"# {new['displayName']}\n\n"
                 "Created from NNKs Project Template.\n\n" + s[s.index("## Structure"):])
        s = s.replace(" (renamed per project)", "")
        readme.write_text(s)

    # 4. Move Kotlin package directories in every source set.
    old_rel = Path(*old["packageName"].split("."))
    new_rel = Path(*new["packageName"].split("."))
    if old_rel != new_rel:
        for src_set in (app / "src").iterdir():
            base = src_set / "java"
            src_dir = base / old_rel
            if not src_dir.exists():
                continue
            tmp = base / "__pkg_move_tmp__"
            shutil.move(str(src_dir), str(tmp))
            # prune now-empty parents of the old package
            parent = (base / old_rel).parent
            while parent != base and parent.exists() and not any(parent.iterdir()):
                parent.rmdir()
                parent = parent.parent
            (base / new_rel).parent.mkdir(parents=True, exist_ok=True)
            shutil.move(str(tmp), str(base / new_rel))

    # 4b. Screenshot reference images are named after the preview's package.
    shots = app / "src/test/screenshots"
    if shots.is_dir() and old["packageName"] != new["packageName"]:
        for img in shots.iterdir():
            if img.name.startswith(old["packageName"] + "."):
                img.rename(shots / (new["packageName"] + img.name[len(old["packageName"]):]))

    # 5. Move the product folder.
    if old["productModule"] != new["productModule"]:
        shutil.move(str(product_old), str(root / "product" / new["productModule"]))

    identity.write_text(json.dumps(new, indent=2) + "\n")

    if a.fresh_git:
        shutil.rmtree(root / ".git", ignore_errors=True)
        subprocess.run(["git", "init", "-q", str(root)], check=True)
        print("Re-initialised git repository.")

    # Enable the tracked git hooks (ktlint on commit, Android Lint on push).
    if (root / ".git").exists() and (root / ".githooks").is_dir():
        subprocess.run(["git", "-C", str(root), "config", "core.hooksPath", ".githooks"], check=True)
        print("Enabled git hooks from .githooks (pre-commit: ktlint, pre-push: Android Lint).")

    # 6. Report leftovers so nothing is silently missed.
    leftovers = []
    for f in text_files(root):
        s = f.read_text()
        for token in {old["packageName"], old["applicationId"], f'{old["themeName"]}Theme'} - \
                {new["packageName"], new["applicationId"], f'{new["themeName"]}Theme'}:
            if re.search(rf"(?<!\w){q(token)}(?!\w)", s):
                leftovers.append(f"{f.relative_to(root)}: still mentions '{token}'")
    print("\nDone." if not leftovers else "\nDone, but check these:\n  " + "\n  ".join(leftovers))


if __name__ == "__main__":
    main()
