package com.alad1nks.oquturbo.feature.kenkozgame.ui

internal fun uniqueStimuli(values: List<String>): List<String> {
    val choices = values.map(String::trim).filter(String::isNotEmpty).distinct()
    require(choices.size >= 4) { "Wide Eye requires at least four distinct choices" }
    return choices
}

internal fun differenceStimuli(values: List<String>): List<Pair<String, String>> {
    val pairs =
        values.mapNotNull { item ->
            val parts = item.split(',').map(String::trim)
            require(parts.size == 2 && parts.all(String::isNotEmpty)) {
                "Invalid KenKoz difference pair: $item"
            }
            if (parts[0] == parts[1]) null else parts[0] to parts[1]
        }
    require(pairs.isNotEmpty()) { "Wide Eye requires at least one contrasting pair" }
    return pairs
}
