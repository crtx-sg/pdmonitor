# `/build` — build profiles and NDK toolchains

Source-controlled, per `docs/13-architecture.md` §13.2.3. This is not Gradle output: the root
project's output directory is moved to `.gradle-out/` so the two do not collide. Module output
stays in the conventional `<module>/build/`.

## `profiles/`

Tier-B configuration (§21.2), resolved by `BuildProfileLoader` in `build-logic`.

`defaults.json` carries every B-parameter with its register default. A profile file overrides only
what §13.2.4 determines for it and inherits the rest. The loader fails the build if:

- a B-parameter resolves to no value, or to one still marked `[VERIFY]` / `[OPEN]`;
- a profile sets an id that is not in the register — if it is not in §21.2, it is not
  configurable;
- a profile declares a library `vendored` with no `external/<library>/VERSION` or no pinned tag;
- the profile is `gated` (currently `standard+face`, pending §13.2.2 and Q7/Q8).

Selection is a build input, never a setting:

```
./gradlew -Ppdmonitor.profile=lean :app:assemble
./gradlew printBuildProfile          # the resolved bundle and its sha256
```

The resolved bundle is written into the artifact as `assets/build-profile.json`, and its id and
sha256 into `BuildConfig`, so the configuration a build was made with stays recoverable from the
build artifact (§13.2.1).

### Library states

`planned` — named by §13.2.4 for this profile but not yet under `external/`. Not compiled in; the
capability is absent at runtime. `vendored` — pinned and compiled in. Every library is currently
`planned`, because none has an individual licence determination against the distribution target
(§13.2.2, Q14).

## `toolchains/`

NDK toolchain configuration, shared across vendored libraries. There is no native code yet, so
this holds only what is already determined; the rest is settled per library in §13.2.6 when the
first one is vendored.

## DEP-4: checksums

Versions are pinned in `gradle/libs.versions.toml` and checked by `tools/vendor-boundary`
(rule DEP-4a). Artifact checksums are Gradle dependency verification; generate the metadata once
a build can run:

```
./gradlew --write-verification-metadata sha256 help
```

Review every entry before committing `gradle/verification-metadata.xml` — the file is only worth
anything if the checksums were checked when they were written.
