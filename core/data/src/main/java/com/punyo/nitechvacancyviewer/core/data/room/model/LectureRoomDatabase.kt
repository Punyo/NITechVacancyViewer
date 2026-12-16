package com.punyo.nitechvacancyviewer.core.data.room.model

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [LectureRoomEntity::class], version = 1)
internal abstract class LectureRoomDatabase : RoomDatabase() {
    abstract fun lectureRoomDao(): LectureRoomDao
}
