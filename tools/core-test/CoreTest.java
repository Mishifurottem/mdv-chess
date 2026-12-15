import mdv.chess.core.Game;
import mdv.chess.core.GameKt;
import mdv.chess.core.Move;
import mdv.chess.core.MoveGeneratorKt;
import mdv.chess.core.PerftKt;
import mdv.chess.core.PgnKt;
import mdv.chess.core.Position;

/**
 * Verificación rápida del núcleo recuperado de la APK original.
 * Se ejecuta con tools/core-check.sh (javac + java, sin Gradle).
 */
public final class CoreTest {
    private static int failures = 0;

    public static void main(String[] args) {
        Position start = Position.INSTANCE.start();
        check("FEN inicial", start.fen(), "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        check("Jugadas legales d1", MoveGeneratorKt.legalMoves(start).size(), 20);
        check("Perft d2", PerftKt.perft(start, 2), 400);
        check("Perft d3", PerftKt.perft(start, 3), 8902);
        check("Perft d4", PerftKt.perft(start, 4), 197281);

        Position kiwipete = Position.INSTANCE.parse("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1");
        check("Kiwipete d1", PerftKt.perft(kiwipete, 1), 48);
        check("Kiwipete d2", PerftKt.perft(kiwipete, 2), 2039);
        check("Kiwipete d3", PerftKt.perft(kiwipete, 3), 97862);

        Position mate = Position.INSTANCE.parse("rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2");
        Move qh4 = null;
        for (Move m : MoveGeneratorKt.legalMoves(mate)) {
            if (m.getUci().equals("d8h4")) qh4 = m;
        }
        check("Mate del loco", MoveGeneratorKt.isCheckmate(MoveGeneratorKt.makeMove(mate, qh4)), true);

        check("Material insuficiente K vs K",
                GameKt.isInsufficientMaterial(Position.INSTANCE.parse("8/8/4k3/8/8/4K3/8/8 w - - 0 1")), true);
        check("Material suficiente K+Q",
                GameKt.isInsufficientMaterial(Position.INSTANCE.parse("8/8/4k3/8/8/4K3/8/7Q w - - 0 1")), false);

        Game game = new Game(start);
        game.playSan("e4");
        game.playSan("e5");
        game.playSan("Nf3");
        check("SAN e4 e5 Nf3", game.getPosition().fen(), "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2");
        check("Clave de repetición no nula", GameKt.repetitionKey(start) != null, true);

        // --- Enroque ---
        Position castle = Position.INSTANCE.parse("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        Move shortCastle = null;
        Move longCastle = null;
        for (Move m : MoveGeneratorKt.legalMoves(castle)) {
            if (m.getUci().equals("e1g1")) shortCastle = m;
            if (m.getUci().equals("e1c1")) longCastle = m;
        }
        check("Enroque corto legal", shortCastle != null, true);
        check("Enroque largo legal", longCastle != null, true);
        Position afterShort = MoveGeneratorKt.makeMove(castle, shortCastle);
        check("Rey en g1", afterShort.pieceAt(6), 'K');
        check("Torre en f1", afterShort.pieceAt(5), 'R');
        Position afterLong = MoveGeneratorKt.makeMove(castle, longCastle);
        check("Rey en c1", afterLong.pieceAt(2), 'K');
        check("Torre en d1", afterLong.pieceAt(3), 'R');

        // --- Captura al paso ---
        Position ep = Position.INSTANCE.parse("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2");
        Move exd6 = null;
        for (Move m : MoveGeneratorKt.legalMoves(ep)) if (m.getUci().equals("e5d6")) exd6 = m;
        check("Al paso legal", exd6 != null, true);
        check("Al paso marcado", exd6 != null && exd6.getEnPassant(), true);
        Position afterEp = MoveGeneratorKt.makeMove(ep, exd6);
        check("Peón blanco en d6", afterEp.pieceAt(43), 'P');
        check("Peón negro capturado al paso", afterEp.pieceAt(35), '.');

        // --- Promoción ---
        Position promo = Position.INSTANCE.parse("4k3/P7/8/8/8/8/8/4K3 w - - 0 1");
        Move promote = null;
        for (Move m : MoveGeneratorKt.legalMoves(promo)) if (m.getUci().equals("a7a8q")) promote = m;
        check("Promoción a dama legal", promote != null, true);
        check("Dama en a8", promote == null ? '?' : MoveGeneratorKt.makeMove(promo, promote).pieceAt(56), 'Q');

        // --- Ahogado ---
        Position stale = Position.INSTANCE.parse("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1");
        check("Ahogado detectado", MoveGeneratorKt.isStalemate(stale), true);
        check("Ahogado no es mate", MoveGeneratorKt.isCheckmate(stale), false);

        // --- Repetición triple ---
        Game rep = new Game(Position.INSTANCE.start());
        rep.playSan("Nf3");
        rep.playSan("Nf6");
        rep.playSan("Ng1");
        rep.playSan("Ng8");
        rep.playSan("Nf3");
        rep.playSan("Nf6");
        rep.playSan("Ng1");
        rep.playSan("Ng8");
        check("Repetición triple", rep.isThreefoldRepetition(), true);

        // --- FEN ida y vuelta ---
        String kfen = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
        check("FEN ida y vuelta", Position.INSTANCE.parse(kfen).fen(), kfen);

        // --- SAN ida y vuelta ---
        Move e4 = null;
        for (Move m : MoveGeneratorKt.legalMoves(start)) if (m.getUci().equals("e2e4")) e4 = m;
        check("SAN e4", PgnKt.san(start, e4), "e4");
        check("SAN parse e4", PgnKt.parseSan(start, "e4").getUci(), "e2e4");

        if (failures == 0) {
            System.out.println("TODO OK");
        } else {
            System.out.println(failures + " FALLOS");
            System.exit(1);
        }
    }

    private static void check(String label, Object actual, Object expected) {
        if (String.valueOf(expected).equals(String.valueOf(actual))) {
            System.out.println("OK   " + label + " = " + actual);
        } else {
            failures++;
            System.out.println("FAIL " + label + ": esperado " + expected + ", obtenido " + actual);
        }
    }
}
