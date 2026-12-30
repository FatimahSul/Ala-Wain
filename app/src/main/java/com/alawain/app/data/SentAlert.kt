package com.alawain.app.data

import androidx.room.Entity
import java.time.LocalDate

/** Remembers an alert, so each limit speaks up once per cycle. */
@Entity(tableName = "sent_alerts", primaryKeys = ["cycleStart", "scope", "threshold"])
data class SentAlert(val cycleStart: LocalDate, val scope: String, val threshold: Int)
