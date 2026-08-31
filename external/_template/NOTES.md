# <library> — vendoring notes

## Licence determination [REG]

Distribution target: commercial closed-source Android application (B-13).

| Question | Answer | Evidence |
|---|---|---|
| Licence and version | | |
| Permits static linking into a distributed closed-source binary? | | |
| Permits distribution in an app store? | | |
| Attribution obligations | | |
| Patent or field-of-use restrictions | | |
| If not distributable on-device: does it move to the server tier? | | |

§13.2.2 names openSMILE (historically dual-licensed), Praat/Parselmouth and OpenFace 2.0 as the
ones most likely to fail here. Do not assume any of them.

## Why this version

## Known issues

## Upgrade blockers

## Local patches

One line per file in `patches/`, saying what it changes and why it cannot go upstream.

## Features this library is pinned to

Per §8.4.2a exactly one tool computes a given feature. List them here and in the build profile.
