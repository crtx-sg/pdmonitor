# `config/` — runtime feature flags

Tier-R configuration (`docs/21-configuration.md` §21.4). Owned by slice 1, not slice 0; this
directory is a placeholder so the boundary is visible from the start.

Two things constrain whatever lands here:

- **CFG-1.** A runtime setting can never enable a capability the build profile excluded. The
  authority on what is present is `FeatureExtractorRegistry`, and a surface for an absent
  capability is not rendered at all — not rendered and greyed out.
- **If it is not in §21.4, it is not configurable.** The register is normative. Adding a flag
  means adding a row there first, with its tier and its effect-of-change.

R-08 deserves specific care: the tap debounce window is a UI accessibility setting and **must not
reach the tapping test**, where the inter-tap interval is the measurement. Keep UI input handling
and test measurement in separate code paths.
