package com.punyo.nitechvacancyviewer.data.building.model

data class Building(
    val id: String,
    val roomDisplayNames: Array<String>,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Building

        if (id != other.id) return false
        if (!roomDisplayNames.contentEquals(other.roomDisplayNames)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + roomDisplayNames.contentHashCode()
        return result
    }
}
