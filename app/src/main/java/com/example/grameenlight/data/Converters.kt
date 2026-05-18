package com.example.grameenlight.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromPoleStatus(value: PoleStatus) = value.name

    @TypeConverter
    fun toPoleStatus(value: String) = PoleStatus.valueOf(value)

    @TypeConverter
    fun fromRepairStatus(value: RepairStatus) = value.name

    @TypeConverter
    fun toRepairStatus(value: String) = RepairStatus.valueOf(value)
}
