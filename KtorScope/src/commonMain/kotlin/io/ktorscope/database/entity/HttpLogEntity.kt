package io.ktorscope.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.ktorscope.model.HttpLogEntry

@Entity("http_log")
data class HttpLogEntity(
    val log: HttpLogEntry,
    val timeStamp: Long = log.timestampMillis,
    @PrimaryKey(autoGenerate = false) val id: String = log.id,
)



