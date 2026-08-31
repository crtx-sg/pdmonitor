#!/usr/bin/env python3
"""Tests for the vendor/module boundary check.

Run: python3 -m unittest discover -s tools/vendor-boundary -v

Each test builds a throwaway repo, plants one violation, and asserts the exact rule fires --
and, just as importantly, that the same construct in an adapter or under external/ does not.
A check that only ever passes is indistinguishable from no check at all.
"""

import json
import shutil
import tempfile
import unittest
from pathlib import Path

import vendor_boundary as vb

REPO_ROOT = Path(__file__).resolve().parents[2]
RULES_FILE = Path(__file__).resolve().parent / "boundary-rules.json"

CATALOG = """[versions]
agp = "8.13.2"
kotlin = "2.2.20"

[libraries]
foo = { module = "a:b", version.ref = "agp" }
"""


class BoundaryTestCase(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp(prefix="pdmonitor-boundary-"))
        self.addCleanup(shutil.rmtree, self.tmp, True)
        self.write("gradle/libs.versions.toml", CATALOG)

    def write(self, rel, text):
        path = self.tmp / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")
        return path

    def run_check(self):
        rules = vb.Rules(json.loads(RULES_FILE.read_text(encoding="utf-8")), self.tmp)
        return vb.run(self.tmp, rules)

    def rules_fired(self):
        return sorted({v.rule for v in self.run_check()})

    def assertClean(self):
        violations = self.run_check()
        self.assertEqual([], [v.render() for v in violations])


class CleanRepo(BoundaryTestCase):
    def test_empty_repo_is_clean(self):
        self.assertClean()

    def test_ordinary_sources_are_clean(self):
        self.write("app/src/main/cpp/shell.cpp", '#include <string>\n#include "shell.h"\n')
        self.write(
            "app/src/main/kotlin/com/pdmonitor/app/Main.kt",
            "package com.pdmonitor.app\n\nimport com.pdmonitor.features.api.Capability\n",
        )
        self.assertClean()


class Dep1VendorHeaders(BoundaryTestCase):
    def test_include_resolving_into_external_is_a_violation(self):
        self.write(
            "app/src/main/cpp/probe.cpp",
            '#include "../../../../external/opensmile/upstream/src/smile.hpp"\n',
        )
        self.assertEqual(["DEP-1"], self.rules_fired())

    def test_seeded_vendor_header_prefix_is_a_violation(self):
        self.write("core/src/main/cpp/features.cpp", "#include <smileapi/SMILEapi.h>\n")
        self.assertEqual(["DEP-1"], self.rules_fired())

    def test_sensing_may_not_include_a_vendor_header(self):
        self.write("sensing/src/main/cpp/capture.cpp", "#include <essentia/algorithm.h>\n")
        self.assertEqual(["DEP-1"], self.rules_fired())

    def test_features_api_may_not_include_a_vendor_header(self):
        self.write("features/api/src/main/cpp/contract.h", "#include <mediapipe/face.h>\n")
        self.assertEqual(["DEP-1"], self.rules_fired())

    def test_adapter_may_include_a_vendor_header(self):
        self.write(
            "features/adapters/opensmile/src/main/cpp/bridge.cpp",
            "#include <smileapi/SMILEapi.h>\n",
        )
        self.assertClean()

    def test_external_tree_may_include_its_own_headers(self):
        self.write("external/opensmile/upstream/src/smile.cpp", "#include <smileapi/SMILEapi.h>\n")
        # The library itself is incomplete, so only the layout rule should fire.
        self.assertEqual(["EXT-1"], self.rules_fired())

    def test_bare_vendor_header_name_is_a_violation(self):
        # whisper.cpp exposes a top-level whisper.h, so the signature is a bare file name rather
        # than a directory prefix.
        self.write("app/src/main/cpp/probe.cpp", "#include <whisper.h>\n")
        self.assertEqual(["DEP-1"], self.rules_fired())

    def test_vendor_json_declared_signature_is_picked_up(self):
        self.write(
            "external/acmedsp/vendor.json",
            json.dumps(
                {
                    "library": "acmedsp",
                    "header_prefixes": ["acme/dsp/"],
                    "jvm_packages": ["com.acme.dsp"],
                }
            ),
        )
        self.write("app/src/main/cpp/probe.cpp", "#include <acme/dsp/core.h>\n")
        fired = self.rules_fired()
        self.assertIn("DEP-1", fired)

    def test_jvm_vendor_import_is_a_violation(self):
        self.write(
            "core/src/main/kotlin/com/pdmonitor/core/X.kt",
            "package com.pdmonitor.core\n\nimport com.audeering.opensmile.Smile\n",
        )
        self.assertEqual(["DEP-1"], self.rules_fired())


class Mod1AdapterImports(BoundaryTestCase):
    def test_app_may_not_import_an_adapter(self):
        self.write(
            "app/src/main/kotlin/com/pdmonitor/app/Wire.kt",
            "package com.pdmonitor.app\n\n"
            "import com.pdmonitor.features.adapters.opensmile.OpenSmileExtractor\n",
        )
        self.assertEqual(["MOD-1"], self.rules_fired())

    def test_app_may_import_features_api(self):
        self.write(
            "app/src/main/kotlin/com/pdmonitor/app/Wire.kt",
            "package com.pdmonitor.app\n\n"
            "import com.pdmonitor.features.api.FeatureExtractorRegistry\n",
        )
        self.assertClean()


class Mod2Mod3ModuleGraph(BoundaryTestCase):
    def test_app_may_not_compile_against_an_adapter(self):
        self.write(
            "app/build.gradle.kts",
            'dependencies {\n    implementation(project(":features:adapters:opensmile"))\n}\n',
        )
        self.assertEqual(["MOD-2"], self.rules_fired())

    def test_app_may_put_an_adapter_on_the_runtime_classpath(self):
        self.write(
            "app/build.gradle.kts",
            'dependencies {\n    runtimeOnly(project(":features:adapters:opensmile"))\n}\n',
        )
        self.assertClean()

    def test_core_may_not_depend_on_sensing(self):
        self.write(
            "core/build.gradle.kts",
            'dependencies {\n    implementation(project(":sensing"))\n}\n',
        )
        self.assertEqual(["MOD-3"], self.rules_fired())

    def test_features_api_may_depend_on_nothing(self):
        self.write(
            "features/api/build.gradle.kts",
            'dependencies {\n    implementation(project(":core"))\n}\n',
        )
        self.assertEqual(["MOD-3"], self.rules_fired())

    def test_adapter_may_depend_on_api_and_external(self):
        self.write(
            "features/adapters/opensmile/build.gradle.kts",
            "dependencies {\n"
            '    api(project(":features:api"))\n'
            '    implementation(project(":external:opensmile"))\n'
            "}\n",
        )
        self.assertClean()

    def test_unknown_module_must_be_added_to_the_matrix(self):
        self.write(
            "sensing/extra/build.gradle.kts",
            'dependencies {\n    implementation(project(":core"))\n}\n',
        )
        self.assertEqual(["MOD-3"], self.rules_fired())

    def test_commented_dependency_is_ignored(self):
        self.write(
            "core/build.gradle.kts",
            'dependencies {\n    // implementation(project(":sensing"))\n}\n',
        )
        self.assertClean()

    def test_cmake_in_app_may_not_reach_external(self):
        self.write(
            "app/src/main/cpp/CMakeLists.txt",
            "add_subdirectory(../../../../external/opensmile/build opensmile)\n",
        )
        self.assertEqual(["MOD-2"], self.rules_fired())


class Dep4aPinning(BoundaryTestCase):
    def test_dynamic_version_fails(self):
        self.write("gradle/libs.versions.toml", '[versions]\nagp = "8.13.+"\n')
        self.assertEqual(["DEP-4a"], self.rules_fired())

    def test_snapshot_fails(self):
        self.write("gradle/libs.versions.toml", '[versions]\nkotlin = "2.2.20-SNAPSHOT"\n')
        self.assertEqual(["DEP-4a"], self.rules_fired())

    def test_range_fails(self):
        self.write("gradle/libs.versions.toml", '[versions]\nfoo = "[1.0, 2.0)"\n')
        self.assertEqual(["DEP-4a"], self.rules_fired())

    def test_latest_release_fails(self):
        self.write("gradle/libs.versions.toml", '[versions]\nfoo = "latest.release"\n')
        self.assertEqual(["DEP-4a"], self.rules_fired())

    def test_missing_catalog_fails(self):
        (self.tmp / "gradle" / "libs.versions.toml").unlink()
        self.assertEqual(["DEP-4a"], self.rules_fired())


class Ext1VendoredLayout(BoundaryTestCase):
    def complete_library(self, name="opensmile"):
        base = f"external/{name}"
        for d in ("upstream", "patches", "build"):
            (self.tmp / base / d).mkdir(parents=True, exist_ok=True)
        self.write(f"{base}/LICENSE", "…\n")
        self.write(f"{base}/NOTES.md", "why this version\n")
        self.write(
            f"{base}/VERSION",
            "upstream_url = https://example.invalid/opensmile.git\n"
            "tag = v3.0.2\n"
            "commit = 0000000000000000000000000000000000000000\n"
            "sha256 = 0000000000000000000000000000000000000000000000000000000000000000\n"
            "retrieved = 2026-08-31\n",
        )
        return base

    def test_complete_library_is_clean(self):
        self.complete_library()
        self.assertClean()

    def test_missing_patches_dir_fails(self):
        base = self.complete_library()
        shutil.rmtree(self.tmp / base / "patches")
        self.assertEqual(["EXT-1"], self.rules_fired())

    def test_version_without_checksum_fails(self):
        base = self.complete_library()
        self.write(f"{base}/VERSION", "upstream_url = x\ntag = v1\ncommit = abc\nretrieved = 2026-08-31\n")
        violations = self.run_check()
        self.assertEqual(["EXT-1"], sorted({v.rule for v in violations}))
        self.assertIn("sha256", violations[0].detail)

    def test_template_directory_is_ignored(self):
        (self.tmp / "external" / "_template").mkdir(parents=True)
        self.assertClean()


class RealRepository(unittest.TestCase):
    """The repository as it stands must pass its own check."""

    def test_repo_is_clean(self):
        rules = vb.Rules(json.loads(RULES_FILE.read_text(encoding="utf-8")), REPO_ROOT)
        violations = vb.run(REPO_ROOT, rules)
        self.assertEqual([], [v.render() for v in violations])


if __name__ == "__main__":
    unittest.main()
