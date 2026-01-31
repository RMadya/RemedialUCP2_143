package com.remed.pamucp2.modeldata

import androidx.room.TypeConverter
import com.remed.pamucp2.modeldata.entitas.StatusEksemplar
import com.remed.pamucp2.modeldata.entitas.KondisiFisik
import com.remed.pamucp2.modeldata.entitas.JenisOperasi

/**
 * Type Converters untuk Room Database
 */
class Converters {
    
    @TypeConverter
    fun fromStatusEksemplar(value: StatusEksemplar): String {
        return value.name
    }
    
    @TypeConverter
    fun toStatusEksemplar(value: String): StatusEksemplar {
        return StatusEksemplar.valueOf(value)
    }
    
    @TypeConverter
    fun fromKondisiFisik(value: KondisiFisik): String {
        return value.name
    }
    
    @TypeConverter
    fun toKondisiFisik(value: String): KondisiFisik {
        return KondisiFisik.valueOf(value)
    }
    
    @TypeConverter
    fun fromJenisOperasi(value: JenisOperasi): String {
        return value.name
    }
    
    @TypeConverter
    fun toJenisOperasi(value: String): JenisOperasi {
        return JenisOperasi.valueOf(value)
    }
}
