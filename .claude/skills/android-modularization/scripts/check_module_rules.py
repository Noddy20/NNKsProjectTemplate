#!/usr/bin/env python3
"""Static checker for the android-modularization dependency rules.

Usage: python3 check_module_rules.py <project-root> [--no-visibility]

Finds every module (a directory with build.gradle.kts, excluding build-logic,
buildSrc and build outputs), reads its project dependencies, and reports:

  ERROR  rule violations (implementation deps, upward layers, core->features, ->app)
  WARN   module without a convention.* plugin
  WARN   data/domain api module using an Android plugin
  WARN   public top-level declarations in an implementation module
  WARN   flat include(...) calls in settings.gradle.kts

Exits 1 if there is at least one ERROR. Text-based: confirm findings in the
files before reporting them.
"""
import re
import sys
from pathlib import Path

LAYERS = ["data", "domain", "presentation"]
SKIP_DIRS = {"build", "build-logic", "buildSrc", ".gradle", ".idea", ".git", "gradle"}

DEP_ACCESSOR = re.compile(r"\b(\w+)\s*\(\s*(?:platform\(\s*|testFixtures\(\s*)?projects((?:\.\w+)+)")
DEP_STRING = re.compile(r"\b(\w+)\s*\(\s*project\(\s*\"(:[^\"]+)\"")
DECL = re.compile(r"^((?:[a-z]+\s+)*)(class|interface|object|fun|val|var|typealias)\b")
ANDROID_PLUGIN = re.compile(r"com\.android\.library|convention\.android\.library|plugins\.android\.library|convention\.implementation|convention\.android\.feature")


class Module:
    def __init__(self, path):
        self.path = path
        self.segments = path.lstrip(":").split(":")
        self.group = self.segments[0]
        last = self.segments[-1]
        if self.group == "product" or self.segments == ["app"]:
            self.kind = "app"  # ":app" = legacy root app layout, flagged separately
        elif last == "api":
            self.kind = "api"
        elif last == "implementation":
            self.kind = "implementation"
        else:
            self.kind = "standalone"
        self.layer = next((LAYERS.index(s) for s in self.segments if s in LAYERS), None)


def violation(src, dst):
    if src.path == dst.path:
        return None
    if dst.kind == "app":
        return "nothing may depend on a product app module"
    if dst.kind == "implementation" and src.kind != "app":
        api = dst.path[: -len(":implementation")] + ":api"
        return f"only product app modules may depend on implementation modules; depend on '{api}' instead"
    if src.group == "core" and dst.group == "features":
        return "core modules must not depend on feature modules"
    if src.layer is not None and dst.layer is not None and dst.layer > src.layer:
        return (f"{LAYERS[src.layer]} must not depend on the higher {LAYERS[dst.layer]} layer; "
                "dependencies go to the same layer or lower")
    return None


def camel(segment):
    parts = re.split(r"[-_]", segment)
    return parts[0] + "".join(p[:1].upper() + p[1:] for p in parts[1:])


def strip_comments(text):
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    return re.sub(r"(?<!:)//.*$", "", text, flags=re.M)  # keeps "https://" URLs


def find_modules(root):
    modules = {}
    for build in root.rglob("build.gradle.kts"):
        rel = build.parent.relative_to(root)
        if rel == Path(".") or any(p in SKIP_DIRS for p in rel.parts):
            continue
        modules[":" + ":".join(rel.parts)] = build
    return modules


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    check_visibility = "--no-visibility" not in sys.argv
    if len(args) != 1:
        print(__doc__)
        return 2
    root = Path(args[0]).resolve()
    modules = find_modules(root)
    if not modules:
        print(f"No modules found under {root}")
        return 2

    accessor_to_path = {"." + ".".join(camel(s) for s in p.lstrip(":").split(":")): p for p in modules}
    errors, warnings, no_plugin = [], [], []
    if ":app" in modules:
        warnings.append("app/: legacy root app module; move it to product/<name>/app")

    settings = root / "settings.gradle.kts"
    if settings.exists():
        flat = [l.strip() for l in strip_comments(settings.read_text()).splitlines()
                if re.match(r"\s*include\s*\(\s*\"", l)]
        if flat:
            warnings.append(f"settings.gradle.kts: {len(flat)} flat include(...) call(s); use the modules {{ }} DSL")

    for path, build in sorted(modules.items()):
        mod = Module(path)
        text = strip_comments(build.read_text())
        rel = build.relative_to(root)

        plugins_block = re.search(r"plugins\s*\{(.*?)\}", text, flags=re.S)
        plugins = plugins_block.group(1) if plugins_block else ""
        if "convention." not in plugins:
            no_plugin.append(path)
        if mod.kind == "api" and mod.layer in (0, 1) and ANDROID_PLUGIN.search(plugins):
            warnings.append(f"{rel}: {LAYERS[mod.layer]} api module uses an Android plugin; "
                            "prefer convention.jvm.library unless a contract needs Android types")

        deps = []
        for config, accessor in DEP_ACCESSOR.findall(text):
            target = accessor_to_path.get(accessor)
            if target is None:
                warnings.append(f"{rel}: unknown project accessor 'projects{accessor}'")
                continue
            deps.append((config, target))
        deps += DEP_STRING.findall(text)

        for config, target in deps:
            reason = violation(mod, Module(target))
            if reason:
                errors.append(f"{path} -> {target} ({config}): {reason}")

        if check_visibility and mod.kind == "implementation":
            src = build.parent / "src" / "main"
            for kt in sorted(src.rglob("*.kt")) if src.exists() else []:
                for n, line in enumerate(kt.read_text().splitlines(), 1):
                    m = DECL.match(line)
                    if m and not re.search(r"\b(internal|private)\b", m.group(1)):
                        warnings.append(f"{kt.relative_to(root)}:{n}: public top-level "
                                        f"'{line.strip()[:70]}' in an implementation module; mark it internal")

    if no_plugin:
        listed = ", ".join(no_plugin) if len(no_plugin) <= 5 else (
            ", ".join(no_plugin[:5]) + f" and {len(no_plugin) - 5} more")
        warnings.insert(0, f"{len(no_plugin)} module(s) apply no convention.* plugin, so the build-time "
                           f"module rules don't run there: {listed}")

    print(f"Checked {len(modules)} modules under {root}\n")
    for e in errors:
        print(f"ERROR  {e}")
    for w in warnings:
        print(f"WARN   {w}")
    if not errors and not warnings:
        print("No issues found.")
    print(f"\n{len(errors)} error(s), {len(warnings)} warning(s)")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
