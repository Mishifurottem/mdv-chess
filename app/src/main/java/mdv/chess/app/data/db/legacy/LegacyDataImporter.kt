package mdv.chess.app.data.db.legacy

import mdv.chess.app.data.db.core.CoreImportDao

/**
 * Ejecuta una importación no destructiva.
 *
 * El DAO solo expone inserciones con `IGNORE`: no hay forma de borrar ni
 * actualizar las filas de origen o destino desde aquí. Las posiciones se
 * insertan antes que sus estadísticas por la clave foránea.
 */
class LegacyDataImporter(private val dao: CoreImportDao) {

    fun import(snapshot: LegacySnapshot, now: Long): LegacyImportResult {
        val plan = LegacyImportPlanner.plan(snapshot, now)
        val positions = dao.insertPositions(plan.positions).count { it != -1L }
        val positionStats = dao.insertPositionStats(plan.positionStats).count { it != -1L }
        val games = dao.insertGames(plan.games).count { it != -1L }
        val recentGame = plan.recentGame
            ?.let { dao.insertRecentGame(it) }
            ?.takeIf { it != -1L }
            ?.let { 1 } ?: 0
        val statistics = dao.insertStatistics(plan.statistics).count { it != -1L }
        val openings = dao.insertOpenings(plan.openings).count { it != -1L }
        return LegacyImportResult(
            games = games,
            recentGame = recentGame,
            positions = positions,
            positionStats = positionStats,
            statistics = statistics,
            openings = openings,
        )
    }
}
