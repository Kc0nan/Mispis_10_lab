#!/usr/bin/env python3
"""Check that the program's real output matches the reference fixture."""
import subprocess
from pathlib import Path
root = Path(__file__).resolve().parents[1]
actual = subprocess.check_output(["java","-cp",str(root/"build"),"university.Main"], text=True, encoding="utf-8")
expected = (root/"screenshots/expected-output.txt").read_text(encoding="utf-8")
assert actual == expected, "Default console output differs from fixture"
print("Проверка вывода: OK")
