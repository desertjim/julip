package org.example.app

import kotlinx.serialization.Serializable

// I went with composition over inheritance since all objects have a position
interface CelestialPosition {
    val row: Int
    val column: Int
}

enum class SoloonColor(val value: String) {

    RED("red"),
    BLUE("blue"),
    PURPLE("purple"),
    WHITE("white")
}

enum class ComethDirection(val value: String) {
    UP("up"),
    DOWN("down"),
    LEFT("left"),
    RIGHT("right")
}

@Serializable
class Polyanet(override val column: Int, override val row: Int) : CelestialPosition {
    override fun toString(): String {
        return "Polyanet(column=$column, row=$row)"
    }
}

@Serializable
class Soloons(override val column: Int, override val row: Int, val color: SoloonColor) : CelestialPosition {
    override fun toString(): String {
        return "Soloons(column=$column, row=$row, color=$color)"
    }
}

@Serializable
class Cometh(override val column: Int, override val row: Int, val direction: ComethDirection) : CelestialPosition {
    override fun toString(): String {
        return "Cometh(column=$column, row=$row, direction=$direction)"
    }
}