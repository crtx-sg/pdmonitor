# `external/` — vendored third-party

Every third-party signal-processing, ASR, computer-vision or ML library lives here, out of
application source, compiled separately and linked in per build profile
(`docs/13-architecture.md` §13.2).

Nothing is vendored yet. **No library in §8.4 has an individual licence determination against
the actual distribution target** — a closed-source Android application distributed commercially
(§13.2.2, Q14). That determination comes from prompt-pack module 3.3b and gates slice 7. Until it
exists, `build/profiles/*.json` mark the libraries `planned`: named by §13.2.4, not compiled in,
capability absent at runtime.

## Layout, per library

Copy `_template/`. `tools/vendor-boundary` (rule EXT-1) fails the build if any of it is missing.

```
external/<library>/
    upstream/     pristine source at a pinned tag. Never edited in place (DEP-8)
    patches/      local changes, as discrete patch files applied at build time
    build/        per-ABI build scripts, CMake toolchain files
    LICENSE       the upstream licence text, verbatim
    VERSION       tag/commit, checksum, upstream URL, retrieval date (DEP-4, DEP-5)
    NOTES.md      why this version, known issues, upgrade blockers
    vendor.json   header prefixes and JVM packages, so the boundary check knows what to look for
```

## Rules the build enforces

| Rule | Enforced by |
|---|---|
| DEP-1 — application code cannot include a vendor header | `tools/vendor-boundary`, wired into every compile task |
| DEP-4 — pinned tag or commit plus checksum | `VERSION` keys, checked by EXT-1 |
| DEP-8 — `upstream/` is never edited | `patches/` is the only place local changes exist |
| MOD-2 — only `features/adapters` may link a vendored library | dependency matrix in `tools/vendor-boundary/boundary-rules.json` |

`upstream/` is a pristine copy at the pinned tag. If a change is needed, it is a patch file. This
is what keeps an upstream update tractable, and what makes the exact build that produced a stored
feature value recoverable later (§8.4.2a).

## Adding a library

1. Record the licence determination against the distribution target in `NOTES.md`. Do not start
   without it.
2. `cp -r _template external/<library>` and fill in every file.
3. Write `vendor.json` so the boundary check can see the library's headers and packages.
4. Add one adapter under `features/adapters/<library>/` implementing `features/api`. It is the
   only module that may reference the library.
5. Flip the library's tier-B parameter in `build/profiles/` from `planned` to `vendored` with its
   pinned tag. The build fails if `external/<library>/VERSION` is not there.
6. Declare the pinned tool for each feature it computes (§8.4.2a). Until then `FeatureStamper`
   refuses to stamp its output.
