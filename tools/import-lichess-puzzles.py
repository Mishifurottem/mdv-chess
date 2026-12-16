#!/usr/bin/env python3
"""Importa un subconjunto de puzzles CC0 de Lichess.

Fuente: lichess_db_puzzle.csv.zst (Lichess Open Database, CC0 1.0).
Salida: app/src/main/assets/puzzles/lichess_puzzles.csv
Formato: id|fen|themes|setup|solution|mateIn|rating

Semántica del CSV de Lichess: la FEN es la posición ANTES de Moves[0]; Moves[0]
es la jugada de la partida original (setup) y la solución empieza en Moves[1],
jugada por el bando que mueve tras el setup.

Uso:
  python3 tools/import-lichess-puzzles.py [ruta_al_csv.zst]

El subconjunto se valida después con PuzzleLibraryTest (FEN legal, solución
legal y mate forzado real), así que un puzzle defectuoso rompe las pruebas.
"""
import csv
import io
import sys
from pathlib import Path

import zstandard

SOURCE = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("/tmp/opencode/lichess/lichess_db_puzzle.csv.zst")
OUTPUT = Path(__file__).resolve().parent.parent / "app/src/main/assets/puzzles/lichess_puzzles.csv"

QUOTA = {"mate1": 60, "mate2": 40, "tactics": 40}
MIN_RATING, MAX_RATING = 600, 1800
MIN_POPULARITY = 85
MIN_PLAYS = 300

TACTIC_THEMES = {
    "fork", "pin", "skewer", "discoveredAttack", "hangingPiece",
    "deflection", "attraction", "capturingDefender", "interference",
}


def classify(themes: set[str]) -> tuple[str | None, int]:
    if "mateIn1" in themes:
        return "mate1", 1
    if "mateIn2" in themes:
        return "mate2", 2
    if not themes & {"mateIn3", "mateIn4", "mateIn5"} and themes & TACTIC_THEMES:
        return "tactics", 0
    return None, 0


def main() -> None:
    counts = {k: 0 for k in QUOTA}
    seen_fens: set[str] = set()
    rows: list[str] = []

    with SOURCE.open("rb") as raw, zstandard.ZstdDecompressor().stream_reader(raw) as reader:
        text = io.TextIOWrapper(reader, encoding="utf-8")
        for row in csv.DictReader(text):
            try:
                rating = int(row["Rating"])
                popularity = int(row["Popularity"])
                plays = int(row["NbPlays"])
            except (KeyError, ValueError):
                continue
            if not (MIN_RATING <= rating <= MAX_RATING):
                continue
            if popularity < MIN_POPULARITY or plays < MIN_PLAYS:
                continue
            themes = set(row["Themes"].split())
            kind, mate_in = classify(themes)
            if kind is None or counts[kind] >= QUOTA[kind]:
                continue
            fen = row["FEN"]
            if fen in seen_fens:
                continue
            moves = row["Moves"].split()
            if len(moves) < 2:
                continue
            setup, solution = moves[0], moves[1]
            seen_fens.add(fen)
            counts[kind] += 1
            keep = " ".join(sorted(themes & (TACTIC_THEMES | {"mateIn1", "mateIn2", "endgame"})))
            rows.append(f'{row["PuzzleId"]}|{fen}|{keep}|{setup}|{solution}|{mate_in}|{rating}')
            if all(counts[k] >= QUOTA[k] for k in QUOTA):
                break

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(
        "# Puzzles de Lichess Open Database (CC0 1.0): id|fen|themes|setup|solution|mateIn|rating\n"
        + "\n".join(rows) + "\n",
        encoding="utf-8",
    )
    print(f"Escritos {len(rows)} puzzles en {OUTPUT}: {counts}")


if __name__ == "__main__":
    main()
