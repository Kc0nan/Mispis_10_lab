#!/usr/bin/env python3
"""Forward engineering: generate Java from the editable UML domain model."""
from pathlib import Path
import json
root = Path(__file__).resolve().parents[1]
model = json.loads((root / "model/domain.json").read_text())
for cls in model["classes"]:
    name = cls["name"]
    decl = "public " + ("abstract " if cls["abstract"] else "") + "class " + name
    if cls["extends"]:
        decl += " extends " + cls["extends"]
    lines = ["// Generated from model/domain.json by tools/generate.py.", "package university;", ""]
    lines += ["import " + x + ";" for x in cls["imports"]]
    lines += ["", decl + " {"]
    lines += ["    " + x + ";" for x in cls["fields"]]
    for method in cls["methods"]:
        lines += ["", "    " + method["signature"] + " {"]
        lines += ["        " + x if x else "" for x in method["body"].splitlines()]
        lines += ["    }"]
    lines += ["}", ""]
    (root / "src/main/java/university" / (name + ".java")).write_text("\n".join(lines))
print(f"Generated {len(model['classes'])} domain classes.")
