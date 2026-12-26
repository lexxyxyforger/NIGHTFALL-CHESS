package com.nightfall.chess.core.chess

/** Queued offline pre-move intent validated only after the opponent's reply resolves. */
data class PreMoveSpec(
    val from: Int,
    val to: Int,
    val promo: Int = Piece.NONE,
)

object PreMoveResolver {
    fun resolve(
        position: Position,
        variant: ChessVariant,
        spec: PreMoveSpec,
        crazyhouseState: CrazyhouseState = CrazyhouseState(),
    ): Move? {
        if (spec.from == spec.to || spec.from !in 0..63 || spec.to !in 0..63) return null
        val legal = VariantRules.legalMovesWithDrops(position, variant, crazyhouseState)
        val candidates = legal.filter { !it.isDrop && it.from == spec.from && it.to == spec.to }
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates.first()
        val desiredPromo = if (spec.promo != Piece.NONE) spec.promo else Piece.QUEEN
        return candidates.firstOrNull { it.promo == desiredPromo }
            ?: candidates.firstOrNull { it.promo == Piece.QUEEN }
            ?: candidates.first()
    }
}
