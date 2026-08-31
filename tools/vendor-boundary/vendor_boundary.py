#!/usr/bin/env python3
"""Vendor and module boundary check.

Enforces, as a build failure:

  DEP-1  Application code cannot include a vendor header.
  MOD-1  Application code cannot import an adapter; it reaches extractors only through
         features/api.
  MOD-2  Only features/adapters may depend on a vendored library.
  MOD-3  Module dependencies stay inside the declared matrix (13.2.3).
  DEP-4a Every catalogue version is fixed. No dynamic versions, no snapshots.
  EXT-1  Every vendored library has the 13.2.3 layout, with a pinned tag and checksum.

Why this is a script and not an Android Lint detector: half of DEP-1 is about C/C++ includes
and CMake, which Android Lint does not look at, and CI has to be able to run the check without
configuring an Android SDK. Gradle wires it in through the checkVendorBoundary task, so it fails
the build rather than producing a report.

Usage:
    vendor_boundary.py --root <repo> [--rules <file>] [--json <out>] [--quiet]

Exit status 0 if clean, 1 if any violation, 2 on usage or configuration error.
"""

from __future__ import annotations

import argparse
import fnmatch
import json
import os
import re
import sys
from dataclasses import dataclass, asdict
from pathlib import Path

INCLUDE_RE = re.compile(r'^\s*#\s*include\s*[<"]([^>"]+)[>"]')
IMPORT_RE = re.compile(r'^\s*import\s+([A-Za-z_][\w.]*)')
PROJECT_DEP_RE = re.compile(r'(\w+)\s*\(\s*project\s*\(\s*"(:[^"]*)"')
CMAKE_EXTERNAL_RE = re.compile(r'(^|[\s"\'(/])external/')
DYNAMIC_VERSION_RE = re.compile(r'(\+\s*$)|(^latest\.)|(^\[)|(^\()|(-SNAPSHOT$)|(\+"?$)')


@dataclass(frozen=True)
class Violation:
    rule: str
    path: str
    line: int
    detail: str

    def render(self) -> str:
        where = f"{self.path}:{self.line}" if self.line else self.path
        return f"{where}: [{self.rule}] {self.detail}"


class Rules:
    def __init__(self, data: dict, root: Path):
        self.data = data
        self.root = root
        self.excluded_dirs = set(data.get("excluded_dirs", []))
        self.exclude_module_build_dirs = bool(data.get("excluded_module_build_dirs", True))
        self.scan_roots = list(data.get("scan_roots", []))
        # Longest prefix wins, so features/adapters beats features.
        self.zones = sorted(
            data.get("zones", []), key=lambda z: len(z["prefix"]), reverse=True
        )
        self.default_access = data.get("default_vendor_access", "forbidden")
        self.native_ext = set(data.get("native_extensions", []))
        self.jvm_ext = set(data.get("jvm_extensions", []))
        self.cmake_files = set(data.get("cmake_files", []))
        self.cmake_ext = set(data.get("cmake_extensions", []))
        self.adapter_pkg = data.get("adapter_package_prefix", "")
        self.module_deps = data.get("module_dependencies", {})
        self.version_catalog = data.get("version_catalog")
        self.external_required = list(data.get("external_required_entries", []))
        self.external_version_keys = list(data.get("external_version_required_keys", []))
        self.external_ignored = set(data.get("external_ignored_dirs", []))
        self.signatures = self._load_signatures()

    def _load_signatures(self) -> list[dict]:
        """Seed signatures from the rules file, plus whatever each vendored library declares."""
        sigs = [dict(s) for s in self.data.get("vendor_signature_seeds", [])]
        ext = self.root / "external"
        if ext.is_dir():
            for lib_dir in sorted(p for p in ext.iterdir() if p.is_dir()):
                if lib_dir.name in self.external_ignored:
                    continue
                manifest = lib_dir / "vendor.json"
                if not manifest.is_file():
                    continue
                try:
                    declared = json.loads(manifest.read_text(encoding="utf-8"))
                except (OSError, ValueError) as exc:
                    raise SystemExit(f"error: cannot read {manifest}: {exc}")
                sigs.append(
                    {
                        "library": declared.get("library", lib_dir.name),
                        "header_prefixes": declared.get("header_prefixes", []),
                        "jvm_packages": declared.get("jvm_packages", []),
                    }
                )
        return sigs

    def zone_access(self, rel: str) -> tuple[str, str]:
        """Return (zone id, vendor access) for a repo-relative path."""
        norm = rel.replace(os.sep, "/")
        for zone in self.zones:
            prefix = zone["prefix"].rstrip("/")
            if norm == prefix or norm.startswith(prefix + "/"):
                return zone["id"], zone["vendor_access"]
        return "(unzoned)", self.default_access


def iter_files(root: Path, rules: Rules):
    for scan_root in rules.scan_roots:
        base = root / scan_root
        if not base.exists():
            continue
        for dirpath, dirnames, filenames in os.walk(base):
            rel_dir = Path(dirpath).relative_to(root).as_posix()
            pruned = []
            for d in dirnames:
                if d in rules.excluded_dirs:
                    continue
                # Module output directories are called build/. The repo-root build/ holds the
                # source-controlled profiles and toolchains (13.2.3); it is not a scan root, so
                # pruning every build/ encountered here only drops build output.
                if rules.exclude_module_build_dirs and d == "build":
                    continue
                pruned.append(d)
            dirnames[:] = sorted(pruned)
            for name in sorted(filenames):
                yield Path(dirpath) / name, f"{rel_dir}/{name}" if rel_dir else name


def read_lines(path: Path) -> list[str]:
    try:
        return path.read_text(encoding="utf-8", errors="replace").splitlines()
    except OSError:
        return []


def matches_header(include: str, sig: dict) -> bool:
    inc = include.replace("\\", "/")
    for prefix in sig.get("header_prefixes", []):
        p = prefix.replace("\\", "/")
        if inc == p or inc.startswith(p) or f"/{p}" in inc:
            return True
    return False


def check_native(path: Path, rel: str, zone: str, rules: Rules) -> list[Violation]:
    out = []
    for n, line in enumerate(read_lines(path), start=1):
        m = INCLUDE_RE.match(line)
        if not m:
            continue
        inc = m.group(1)
        norm = inc.replace("\\", "/")
        if norm.startswith("external/") or "/external/" in norm or "../external" in norm:
            out.append(
                Violation(
                    "DEP-1",
                    rel,
                    n,
                    f"zone '{zone}' includes a header that resolves into external/: "
                    f'"{inc}". Application code reaches extractors only through features/api.',
                )
            )
            continue
        for sig in rules.signatures:
            if matches_header(inc, sig):
                out.append(
                    Violation(
                        "DEP-1",
                        rel,
                        n,
                        f"zone '{zone}' includes vendor header \"{inc}\" "
                        f"(library '{sig['library']}'). Put it behind an adapter under "
                        f"features/adapters/ that implements features/api.",
                    )
                )
                break
    return out


def check_jvm(path: Path, rel: str, zone: str, rules: Rules) -> list[Violation]:
    out = []
    for n, line in enumerate(read_lines(path), start=1):
        m = IMPORT_RE.match(line)
        if not m:
            continue
        pkg = m.group(1)
        for sig in rules.signatures:
            for vendor_pkg in sig.get("jvm_packages", []):
                if pkg == vendor_pkg or pkg.startswith(vendor_pkg + "."):
                    out.append(
                        Violation(
                            "DEP-1",
                            rel,
                            n,
                            f"zone '{zone}' imports vendor package '{pkg}' "
                            f"(library '{sig['library']}').",
                        )
                    )
        if rules.adapter_pkg and (
            pkg == rules.adapter_pkg or pkg.startswith(rules.adapter_pkg + ".")
        ):
            out.append(
                Violation(
                    "MOD-1",
                    rel,
                    n,
                    f"zone '{zone}' imports adapter '{pkg}' directly. Application code depends "
                    f"only on features/api; adapters are discovered at runtime.",
                )
            )
    return out


def check_cmake(path: Path, rel: str, zone: str) -> list[Violation]:
    out = []
    for n, line in enumerate(read_lines(path), start=1):
        stripped = line.split("#", 1)[0]
        if CMAKE_EXTERNAL_RE.search(stripped):
            out.append(
                Violation(
                    "MOD-2",
                    rel,
                    n,
                    f"zone '{zone}' references external/ from CMake. Only features/adapters "
                    f"links a vendored library.",
                )
            )
    return out


def module_id_for(rel: str) -> str | None:
    parts = rel.split("/")
    if parts[-1] not in ("build.gradle.kts", "build.gradle"):
        return None
    segments = parts[:-1]
    return ":" + ":".join(segments) if segments else None


def dep_rules_for(module: str, rules: Rules) -> dict | None:
    if module in rules.module_deps:
        return rules.module_deps[module]
    for pattern, spec in rules.module_deps.items():
        if "*" in pattern and fnmatch.fnmatch(module, pattern):
            return spec
    return None


def allowed(target: str, patterns: list[str]) -> bool:
    return any(target == p or ("*" in p and fnmatch.fnmatch(target, p)) for p in patterns)


def check_build_file(path: Path, rel: str, rules: Rules) -> list[Violation]:
    module = module_id_for(rel)
    if module is None:
        return []
    spec = dep_rules_for(module, rules)
    out = []
    for n, line in enumerate(read_lines(path), start=1):
        stripped = line.split("//", 1)[0]
        for configuration, target in PROJECT_DEP_RE.findall(stripped):
            is_vendor = target.startswith(":external") or target.startswith(":features:adapters")
            if spec is None:
                out.append(
                    Violation(
                        "MOD-3",
                        rel,
                        n,
                        f"module '{module}' is not in the dependency matrix in "
                        f"tools/vendor-boundary/boundary-rules.json. Add it there before adding "
                        f"a dependency on '{target}'.",
                    )
                )
                continue
            if allowed(target, spec.get("allow", [])):
                continue
            if allowed(target, spec.get("runtime_only", [])):
                if configuration != "runtimeOnly":
                    out.append(
                        Violation(
                            "MOD-2",
                            rel,
                            n,
                            f"module '{module}' declares '{configuration}(project(\"{target}\"))'. "
                            f"An adapter may only be on the runtime classpath "
                            f"(runtimeOnly), so application code cannot compile against it.",
                        )
                    )
                continue
            rule = "MOD-2" if is_vendor else "MOD-3"
            out.append(
                Violation(
                    rule,
                    rel,
                    n,
                    f"module '{module}' may not depend on '{target}'. "
                    f"Allowed: {spec.get('allow', []) + spec.get('runtime_only', [])}.",
                )
            )
    return out


def check_version_catalog(root: Path, rules: Rules) -> list[Violation]:
    if not rules.version_catalog:
        return []
    path = root / rules.version_catalog
    if not path.is_file():
        return [
            Violation("DEP-4a", rules.version_catalog, 0, "version catalogue is missing.")
        ]
    out = []
    in_versions = False
    for n, line in enumerate(read_lines(path), start=1):
        stripped = line.split("#", 1)[0].strip()
        if not stripped:
            continue
        if stripped.startswith("["):
            in_versions = stripped == "[versions]"
            continue
        if in_versions and "=" in stripped:
            key, _, raw = stripped.partition("=")
            value = raw.strip().strip('"').strip("'")
            if DYNAMIC_VERSION_RE.search(value):
                out.append(
                    Violation(
                        "DEP-4a",
                        rules.version_catalog,
                        n,
                        f"'{key.strip()}' is not pinned: '{value}'. Every dependency carries a "
                        f"fixed version (DEP-4).",
                    )
                )
    return out


def check_external_layout(root: Path, rules: Rules) -> list[Violation]:
    ext = root / "external"
    if not ext.is_dir():
        return []
    out = []
    for lib_dir in sorted(p for p in ext.iterdir() if p.is_dir()):
        if lib_dir.name in rules.external_ignored:
            continue
        rel = f"external/{lib_dir.name}"
        for entry in rules.external_required:
            if not (lib_dir / entry).exists():
                out.append(
                    Violation(
                        "EXT-1", rel, 0, f"missing '{entry}' (13.2.3 vendored library layout)."
                    )
                )
        version_file = lib_dir / "VERSION"
        if version_file.is_file():
            text = version_file.read_text(encoding="utf-8", errors="replace")
            keys = {
                line.split("=", 1)[0].split(":", 1)[0].strip().lower()
                for line in text.splitlines()
                if line.strip() and not line.lstrip().startswith("#")
            }
            for required in rules.external_version_keys:
                if required.lower() not in keys:
                    out.append(
                        Violation(
                            "EXT-1",
                            f"{rel}/VERSION",
                            0,
                            f"missing '{required}'. DEP-4 requires a pinned tag or commit plus "
                            f"a checksum, and DEP-5 requires the version to be recoverable.",
                        )
                    )
    return out


def run(root: Path, rules: Rules) -> list[Violation]:
    violations: list[Violation] = []
    for path, rel in iter_files(root, rules):
        zone, access = rules.zone_access(rel)
        if access == "exempt":
            continue
        suffix = path.suffix
        name = path.name
        if name in ("build.gradle.kts", "build.gradle"):
            violations += check_build_file(path, rel, rules)
        if access == "allowed":
            continue
        if suffix in rules.native_ext:
            violations += check_native(path, rel, zone, rules)
        elif suffix in rules.jvm_ext:
            violations += check_jvm(path, rel, zone, rules)
        if name in rules.cmake_files or suffix in rules.cmake_ext:
            violations += check_cmake(path, rel, zone)
    violations += check_version_catalog(root, rules)
    violations += check_external_layout(root, rules)
    return violations


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--root", default=".", help="repository root")
    parser.add_argument("--rules", default=None, help="path to boundary-rules.json")
    parser.add_argument("--json", dest="json_out", default=None, help="write a JSON report here")
    parser.add_argument("--quiet", action="store_true")
    args = parser.parse_args(argv)

    root = Path(args.root).resolve()
    rules_path = (
        Path(args.rules).resolve()
        if args.rules
        else root / "tools" / "vendor-boundary" / "boundary-rules.json"
    )
    if not rules_path.is_file():
        print(f"error: rules file not found: {rules_path}", file=sys.stderr)
        return 2
    try:
        rules = Rules(json.loads(rules_path.read_text(encoding="utf-8")), root)
    except ValueError as exc:
        print(f"error: malformed rules file {rules_path}: {exc}", file=sys.stderr)
        return 2

    violations = run(root, rules)

    if args.json_out:
        out = Path(args.json_out)
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(
            json.dumps(
                {"root": str(root), "violations": [asdict(v) for v in violations]}, indent=2
            )
            + "\n",
            encoding="utf-8",
        )

    if violations:
        print(f"{len(violations)} boundary violation(s):", file=sys.stderr)
        for v in violations:
            print(f"  {v.render()}", file=sys.stderr)
        return 1
    if not args.quiet:
        print("vendor/module boundary: clean")
    return 0


if __name__ == "__main__":
    sys.exit(main())
