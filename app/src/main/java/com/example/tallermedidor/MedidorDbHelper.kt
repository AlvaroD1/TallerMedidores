package com.example.tallermedidor

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
class MedidorDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "medidores.db"
        private const val DB_VERSION = 1

        const val TABLA = "medidores"
        const val COL_ID = "id"
        const val COL_CODIGO = "codigo"
        const val COL_NUMERO = "numero"
        const val COL_BARRIO = "barrio"
        const val COL_LATITUD = "latitud"
        const val COL_LONGITUD = "longitud"
        const val COL_FECHA = "fecha"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CODIGO TEXT NOT NULL,
                $COL_NUMERO TEXT NOT NULL,
                $COL_BARRIO TEXT NOT NULL,
                $COL_LATITUD REAL NOT NULL,
                $COL_LONGITUD REAL NOT NULL,
                $COL_FECHA TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }

    /** Inserta un medidor y devuelve el id generado (-1 si falla). */
    fun insertar(medidor: Medidor): Long {
        val valores = ContentValues().apply {
            put(COL_CODIGO, medidor.codigo)
            put(COL_NUMERO, medidor.numero)
            put(COL_BARRIO, medidor.barrio)
            put(COL_LATITUD, medidor.latitud)
            put(COL_LONGITUD, medidor.longitud)
            put(COL_FECHA, medidor.fecha)
        }
        return writableDatabase.insert(TABLA, null, valores)
    }

    /** Devuelve todos los medidores guardados, del más reciente al más antiguo. */
    fun obtenerTodos(): List<Medidor> {
        val lista = mutableListOf<Medidor>()
        readableDatabase.query(
            TABLA, null, null, null, null, null, "$COL_ID DESC"
        ).use { c ->
            while (c.moveToNext()) {
                lista.add(
                    Medidor(
                        id = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        codigo = c.getString(c.getColumnIndexOrThrow(COL_CODIGO)),
                        numero = c.getString(c.getColumnIndexOrThrow(COL_NUMERO)),
                        barrio = c.getString(c.getColumnIndexOrThrow(COL_BARRIO)),
                        latitud = c.getDouble(c.getColumnIndexOrThrow(COL_LATITUD)),
                        longitud = c.getDouble(c.getColumnIndexOrThrow(COL_LONGITUD)),
                        fecha = c.getString(c.getColumnIndexOrThrow(COL_FECHA))
                    )
                )
            }
        }
        return lista
    }
}
