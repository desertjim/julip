package org.example.app


class InvalidInputException(override val message: String?) : Exception()

// I first thought the challenge might be to just do simple looping through a specified row and column dimension,
// But then, once I got the map working, this solution didn't feel as robust since it's limited to drawing x layouts.
// I'm leaving it here for accuracy
fun generatePolaynetsToPlace(galaxyRow: Int, galaxyColumn: Int, border: Int): List<Polyanet> {
    // Possible improvements to consider:
    if (galaxyColumn < 1) {
        throw InvalidInputException("Expected galaxyColum to be at least 1 but was $galaxyColumn")
    } else if (galaxyRow < 1) {
        throw InvalidInputException("Expected galaxyRow to be at least 1 but was $galaxyRow")
    } else if (border < 0) {
        throw InvalidInputException("Expected border to be at least 0 but was $border")
    }

    val polyanetsPlaced = mutableListOf<Polyanet>()
    for (row in 1..galaxyRow) {
        for (column in 1..galaxyColumn) {
            if (row <= border || column <= border || row > galaxyRow - border || column > galaxyColumn - border) {
                // Ensure we respect borders

            } else if (row == column) {
                // Ensure we place the on side of the x print("X")
                polyanetsPlaced.add(Polyanet(column, row))
            } else if (row + column == galaxyRow + 1) {
                // Ensure we place the mirrored side
                polyanetsPlaced.add(Polyanet(column, row))

            } else {
                // Technically everything else is nothing

            }
        }

    }
    return polyanetsPlaced
}

