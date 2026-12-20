package mdv.chess.app.data.db.core

/**
 * Puerto de solo lectura hacia CORE.
 *
 * `LocalDataManager` y el dominio de personajes dependen de esta interfaz, no
 * de Room: no pueden escribir en CORE aunque quieran. Las escrituras de CORE
 * están reservadas a la importación controlada ([CoreImportDao]).
 */
interface CoreReadOnlyPort {
    fun games(): List<GameEntity>
    fun game(id: String): GameEntity?
    fun recentGame(): RecentGameEntity?
    fun position(canonicalEpd: String): PositionEntity?

    /** Estadísticas base de una posición (nunca incluye sondas). */
    fun positionStats(canonicalEpd: String): List<PositionStatEntity>

    /** Estadísticas de sonda de una posición (diagnóstico, no perfil base). */
    fun probeStats(canonicalEpd: String): List<PositionStatEntity>

    fun statistics(): List<StatisticEntity>
    fun statistic(id: String): Long?
    fun openings(): List<OpeningEntity>
}

/** Implementación del puerto sobre el DAO de solo lectura de Room. */
class RoomCoreReadOnlyPort(private val dao: CoreReadDao) : CoreReadOnlyPort {
    override fun games(): List<GameEntity> = dao.games()
    override fun game(id: String): GameEntity? = dao.game(id)
    override fun recentGame(): RecentGameEntity? = dao.recentGame()
    override fun position(canonicalEpd: String): PositionEntity? = dao.position(canonicalEpd)
    override fun positionStats(canonicalEpd: String): List<PositionStatEntity> = dao.positionStats(canonicalEpd)
    override fun probeStats(canonicalEpd: String): List<PositionStatEntity> = dao.probeStats(canonicalEpd)
    override fun statistics(): List<StatisticEntity> = dao.statistics()
    override fun statistic(id: String): Long? = dao.statistic(id)
    override fun openings(): List<OpeningEntity> = dao.openings()
}
