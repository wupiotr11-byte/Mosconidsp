package pl.mosconidsp.dsp

/**
 * Każda zmiana parametru to komenda. Ta sama komenda aktualizuje stan lokalny (reducer)
 * i jest kodowana przez [DspProtocol] do ramki wysyłanej do DSP.
 * [key] służy do scalania szybkich zmian suwaka (wysyłana jest tylko ostatnia wartość).
 */
sealed interface DspCommand {
    val key: String

    data class InputGain(val ch: Int, val db: Float) : DspCommand {
        override val key: String get() = "ig$ch"
    }

    data class InputMute(val ch: Int, val mute: Boolean) : DspCommand {
        override val key: String get() = "im$ch"
    }

    data class Route(val out: Int, val input: Int, val cell: RouteCell) : DspCommand {
        override val key: String get() = "rt$out.$input"
    }

    data class OutGain(val ch: Int, val db: Float) : DspCommand {
        override val key: String get() = "og$ch"
    }

    data class OutMute(val ch: Int, val mute: Boolean) : DspCommand {
        override val key: String get() = "om$ch"
    }

    data class OutInvert(val ch: Int, val invert: Boolean) : DspCommand {
        override val key: String get() = "oi$ch"
    }

    data class OutDelay(val ch: Int, val ms: Float) : DspCommand {
        override val key: String get() = "od$ch"
    }

    data class OutCrossover(val ch: Int, val high: Boolean, val xo: Crossover) : DspCommand {
        override val key: String get() = "xo$ch.$high"
    }

    data class OutEq(val ch: Int, val index: Int, val band: EqBand) : DspCommand {
        override val key: String get() = "eq$ch.$index"
    }

    /** Zapis bieżącej konfiguracji do slotu pamięci DSP (do potwierdzenia w protokole). */
    data class StoreSlot(val slot: Int) : DspCommand {
        override val key: String get() = "store$slot"
    }

    /** Odczyt slotu pamięci DSP (do potwierdzenia w protokole). */
    data class RecallSlot(val slot: Int) : DspCommand {
        override val key: String get() = "recall$slot"
    }
}

private inline fun <T> List<T>.mapAt(i: Int, f: (T) -> T): List<T> =
    mapIndexed { idx, v -> if (idx == i) f(v) else v }

fun DspState.apply(cmd: DspCommand): DspState = when (cmd) {
    is DspCommand.InputGain -> copy(inputs = inputs.mapAt(cmd.ch) { it.copy(gainDb = cmd.db) })
    is DspCommand.InputMute -> copy(inputs = inputs.mapAt(cmd.ch) { it.copy(mute = cmd.mute) })
    is DspCommand.Route -> copy(
        routing = routing.mapAt(cmd.out) { row -> row.mapAt(cmd.input) { cmd.cell } }
    )
    is DspCommand.OutGain -> copy(outputs = outputs.mapAt(cmd.ch) { it.copy(gainDb = cmd.db) })
    is DspCommand.OutMute -> copy(outputs = outputs.mapAt(cmd.ch) { it.copy(mute = cmd.mute) })
    is DspCommand.OutInvert -> copy(outputs = outputs.mapAt(cmd.ch) { it.copy(invert = cmd.invert) })
    is DspCommand.OutDelay -> copy(outputs = outputs.mapAt(cmd.ch) { it.copy(delayMs = cmd.ms) })
    is DspCommand.OutCrossover -> copy(
        outputs = outputs.mapAt(cmd.ch) {
            if (cmd.high) it.copy(highPass = cmd.xo) else it.copy(lowPass = cmd.xo)
        }
    )
    is DspCommand.OutEq -> copy(
        outputs = outputs.mapAt(cmd.ch) { o -> o.copy(eq = o.eq.mapAt(cmd.index) { cmd.band }) }
    )
    is DspCommand.StoreSlot, is DspCommand.RecallSlot -> this
}

/** Pełna konfiguracja jako ciąg komend (używane do wysłania całego stanu do DSP). */
fun DspState.toCommands(): List<DspCommand> = buildList {
    inputs.forEachIndexed { i, c ->
        add(DspCommand.InputGain(i, c.gainDb))
        add(DspCommand.InputMute(i, c.mute))
    }
    routing.forEachIndexed { o, row ->
        row.forEachIndexed { i, cell -> add(DspCommand.Route(o, i, cell)) }
    }
    outputs.forEachIndexed { o, ch ->
        add(DspCommand.OutGain(o, ch.gainDb))
        add(DspCommand.OutMute(o, ch.mute))
        add(DspCommand.OutInvert(o, ch.invert))
        add(DspCommand.OutDelay(o, ch.delayMs))
        add(DspCommand.OutCrossover(o, true, ch.highPass))
        add(DspCommand.OutCrossover(o, false, ch.lowPass))
        ch.eq.forEachIndexed { b, band -> add(DspCommand.OutEq(o, b, band)) }
    }
}
