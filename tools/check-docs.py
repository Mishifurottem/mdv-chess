#!/usr/bin/env python3
"""Valida enlaces/anclas locales de los Markdown y la paridad de avisos legales.

Sin dependencias externas. Uso: python3 tools/check-docs.py
Salida: lista de errores y exit code 1 si hay alguno.
"""
from __future__ import annotations

import re
import subprocess
import sys
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

LINK_RE = re.compile(r"\[[^\]]*\]\(([^)\s]+)(?:\s+\"[^\"]*\")?\)")
HTML_RE = re.compile(r'(?:href|src)="([^"]+)"')
EXPLICIT_ANCHOR_RE = re.compile(r'<a\s+(?:id|name)="([^"]+)"', re.IGNORECASE)
HEADING_RE = re.compile(r"^(#{1,6})\s+(.*)$")


def tracked_markdown() -> list[Path]:
    out = subprocess.run(
        ["git", "ls-files", "*.md"], cwd=ROOT, capture_output=True, text=True, check=True
    ).stdout
    return [ROOT / line for line in out.splitlines() if line.strip()]


def slug(text: str) -> str:
    """Aproximación al slug de anclas de GitHub."""
    text = re.sub(r"`([^`]*)`", r"\1", text)      # quita backticks
    text = re.sub(r"\[([^\]]*)\]\([^)]*\)", r"\1", text)  # enlaces -> texto
    text = text.strip().lower()
    out = []
    for ch in text:
        if ch in " -_":
            out.append(ch)
        elif ch.isalnum():
            out.append(ch)
    return "".join(out).replace(" ", "-")


def anchors(path: Path) -> set[str]:
    text = path.read_text(encoding="utf-8", errors="replace")
    found = set(EXPLICIT_ANCHOR_RE.findall(text))
    for line in text.splitlines():
        m = HEADING_RE.match(line)
        if m:
            found.add(slug(m.group(2)))
    return found


def check_links(path: Path) -> list[str]:
    errors: list[str] = []
    text = path.read_text(encoding="utf-8", errors="replace")
    targets = LINK_RE.findall(text) + HTML_RE.findall(text)
    for target in targets:
        if re.match(r"^(https?:|mailto:|tel:)", target):
            continue
        file_part, _, anchor = target.partition("#")
        if file_part:
            dest = (path.parent / file_part).resolve()
            if not dest.exists():
                errors.append(f"{path.relative_to(ROOT)}: enlace roto -> {target}")
                continue
        else:
            dest = path
        if anchor:
            if not dest.is_file():
                errors.append(f"{path.relative_to(ROOT)}: ancla sobre no-archivo -> {target}")
            elif anchor not in anchors(dest):
                errors.append(f"{path.relative_to(ROOT)}: ancla inexistente -> {target}")
    return errors


def check_legal_parity() -> list[str]:
    errors: list[str] = []
    root_notices = ROOT / "THIRD_PARTY_NOTICES.md"
    legal_dir = ROOT / "app/src/main/assets/legal"
    apk_notices = legal_dir / "THIRD_PARTY_NOTICES.md"
    if not apk_notices.exists():
        return ["app/src/main/assets/legal/THIRD_PARTY_NOTICES.md no existe"]
    if root_notices.read_text(encoding="utf-8") != apk_notices.read_text(encoding="utf-8"):
        errors.append("THIRD_PARTY_NOTICES.md (raíz) y assets/legal/ difieren: sincronízalos")
    notices = root_notices.read_text(encoding="utf-8")
    for extra in sorted(legal_dir.iterdir()):
        if extra.name in {"THIRD_PARTY_NOTICES.md"} or not extra.is_file():
            continue
        if extra.name not in notices:
            errors.append(f"assets/legal/{extra.name} no está referenciado en THIRD_PARTY_NOTICES.md")
    return errors


def main() -> int:
    errors: list[str] = []
    for md in tracked_markdown():
        errors.extend(check_links(md))
    errors.extend(check_legal_parity())
    if errors:
        print("\n".join(errors))
        print(f"\n{len(errors)} error(es) de documentación.")
        return 1
    print("Documentación OK: enlaces, anclas y avisos legales en paridad.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
