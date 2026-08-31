# PD Monitor

Longitudinal at-home monitoring for a person with Parkinson's disease. Specification in `docs/`;
agent instructions and invariants in `CLAUDE.md`; slice plan in `build-order.md`.

**Status: slice 0 — repo scaffold.** Module boundaries, `features/api`, the `external/` layout,
build profiles, and the rule that stops application code reaching a vendored library. No
measurement code yet, and deliberately no vendored library: none has an individual licence
determination against the distribution target (§13.2.2, Q14).

## Requirements

JDK 17, Android SDK (compileSdk 36), Python 3.8+ for the boundary check.

## Layout

```
/app                shell, UI, navigation                     Android application
/core               domain logic, no third-party DSP          plain JVM, so that is structural
/sensing            audio, IMU, touch, camera capture         Android library
/features/api       FeatureExtractor contracts                plain JVM, no dependencies at all
/features/adapters  one thin adapter per library              none yet
/external           vendored third-party                      none yet; see external/README.md
/build              build profiles, NDK toolchains            source-controlled, not Gradle output
/config             runtime feature flags                     slice 1
/tools              the boundary check
/build-logic        Gradle convention plugins
/docs               the specification
```

## Building

```
./gradlew :app:assembleDebug                      # standard profile (B-01 default)
./gradlew -Ppdmonitor.profile=lean :app:assemble  # any profile in build/profiles/
./gradlew printBuildProfile                       # resolved tier-B bundle and its sha256
./gradlew check                                   # tests and the boundary check
```

`standard+face` is gated and will refuse to build: the facial module waits on the §13.2.2 licence
determination and on Q7/Q8.

## The two boundaries that carry the design

**`features/api` is the only way application code reaches an extractor.** It has no dependencies,
and nothing else does either: adapters are found through `ServiceLoader`, so no application file
names one. A build profile that excludes a library excludes its adapter, the registry reports the
capability absent, and its surfaces are not rendered at all — not rendered and disabled (CFG-1).

**`external/` is where third-party code lives, and nothing above it may reach in.** Enforced by
`tools/vendor-boundary`, wired into every compile task through `checkVendorBoundary`, so a
violation fails the build rather than filing a report:

| Rule | What fails |
|---|---|
| DEP-1 | an `#include` or `import` of a vendored library from `/app`, `/core`, `/sensing`, `/features/api` |
| MOD-1 | application code importing an adapter instead of `features/api` |
| MOD-2 | anything but `features/adapters` linking a vendored library, or `:app` compiling against an adapter rather than putting it on the runtime classpath |
| MOD-3 | a module dependency outside the declared matrix |
| DEP-4a | a dynamic, ranged or snapshot version in the catalogue |
| EXT-1 | a vendored library missing the §13.2.3 layout, a pinned tag or a checksum |

Run it directly, and read its tests to see exactly what it catches:

```
python3 tools/vendor-boundary/vendor_boundary.py --root .
python3 -m unittest discover -s tools/vendor-boundary -t tools/vendor-boundary -v
```

## Provenance

Every derived value carries three stamps — algorithm version, config-bundle version, and library
identity and version — and there is no way to construct one without all three. `FeatureStamper`
is the only thing that makes a `DerivedFeature`, and it refuses a feature whose pinned tool is not
the one that computed it: tools disagree on nominally identical measures, so a value that changed
because the library changed corrupts the trend (§8.4.2a).

There are no pins declared yet, so stamping fails loudly. That is the intended state, not a gap to
paper over with a default.

## What slice 0 still owes

The DEP-3 licence gate and the DEP-7 SBOM, both in CI. They are blocked on the per-library licence
determinations against the distribution target (§13.2.2, Q14, prompt-pack module 3.3b): a gate
with no determinations behind it would pass everything and prove nothing.
