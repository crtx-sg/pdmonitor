# `features/adapters` — one thin adapter per library

Each vendored library is reached through exactly one adapter implementing `features/api`.
Application code depends only on `features/api`; swapping or removing a library — because a
licence fails, because a better tool appears, or because §8.4.2a's agreement test finds a
discrepancy — must not touch application code (§13.2.3).

There are no adapters yet. No library has cleared its §13.2.2 licence determination, so none is
vendored. See `external/README.md`.

## Shape of an adapter

```
features/adapters/<library>/
    build.gradle.kts        depends on :features:api and :external:<library>, nothing else
    src/main/kotlin/com/pdmonitor/features/adapters/<library>/
    src/main/resources/META-INF/services/com.pdmonitor.features.api.FeatureExtractorProvider
    src/test/kotlin/...     synthetic-signal tests with known ground truth, and pinned values
```

The `META-INF/services` entry is how the adapter is found. There is no registration call in
application code, and no `when` on library name anywhere — a profile that excludes the library
excludes the adapter, `FeatureExtractorRegistry` reports the capability absent, and its surfaces
are not rendered (CFG-1).

## What an adapter is not

It is not a place for feature definitions. An adapter drives one library and maps its output to
`FeatureId`s. Compositions over primitives — pause metrics over VAD boundaries, DDK regularity
over onset times — are C-32-class in-house code and belong in `/core`, not here.

It does not stamp its own output either. It declares its `ExtractorDescriptor`; `FeatureStamper`
applies the algorithm version, config bundle version and library identity, and refuses any
feature whose pinned tool is not this one (§8.4.2a).

## Before an adapter is done

`CLAUDE.md`'s definition of done applies in full: synthetic-signal tests with known ground truth,
pinned feature values in a regression test so a library bump is caught (DEP-6), every parameter
registered in `docs/21-configuration.md`, and sampling integrity recorded in the session quality
verdict.
