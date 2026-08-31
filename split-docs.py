#!/usr/bin/env python3
"""Split the PD Monitor product document into per-section files for docs/.

Usage:  python3 split-docs.py pd-monitor-product-document.md ./docs
Keeps each file small enough that an agent can load only what a task needs.
"""
import re, sys, pathlib

SRC = sys.argv[1] if len(sys.argv) > 1 else "pd-monitor-product-document.md"
OUT = pathlib.Path(sys.argv[2] if len(sys.argv) > 2 else "docs")

# section number -> output filename
MAP = {
    1: "01-overview", 2: "01-overview", 3: "03-clinical-background",
    4: "04-evidence", 5: "05-users", 6: "06-requirements",
    7: "07-test-battery", 8: "08-biomarkers", 9: "09-analytics",
    10: "10-data-model", 11: "11-report", 12: "12-nfr",
    13: "13-architecture", 14: "14-regulatory", 15: "15-validation",
    16: "16-mvp", 17: "17-risks", 18: "18-glossary",
    19: "19-references", 20: "00-decisions", 21: "21-configuration",
}

text = pathlib.Path(SRC).read_text()
OUT.mkdir(parents=True, exist_ok=True)

parts, current, header = {}, [], None
for line in text.splitlines(keepends=True):
    m = re.match(r"^## (\d+)\.", line)
    if m:
        if header is not None:
            parts.setdefault(MAP.get(header, "99-misc"), []).append("".join(current))
        header, current = int(m.group(1)), [line]
    else:
        current.append(line)
if header is not None:
    parts.setdefault(MAP.get(header, "99-misc"), []).append("".join(current))

for name, chunks in parts.items():
    p = OUT / f"{name}.md"
    p.write_text("".join(chunks))
    print(f"{p}  {p.stat().st_size//1024} KB")

(OUT / "README.md").write_text(
    "# Specification\n\nSplit from the PD Monitor product document v1.0.\n"
    "Section numbers in the source are preserved; cross-references like "
    "`\u00a713.2.2` resolve within `13-architecture.md`.\n\n"
    "Start with `00-decisions.md` (locked decisions and open questions), then the file "
    "for your task per the reading map in `CLAUDE.md`.\n"
)
print(f"\n{OUT}/README.md")
