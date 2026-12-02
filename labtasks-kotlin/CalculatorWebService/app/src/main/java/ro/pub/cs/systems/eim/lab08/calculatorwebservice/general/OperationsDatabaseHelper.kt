package ro.pub.cs.systems.eim.lab08.calculatorwebservice.general

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class OperationsDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    Constants.DATABASE_NAME,
    null,
    Constants.DATABASE_VERSION
) {

    // se apelează O SINGURĂ DATĂ, când baza de date nu există încă
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ${Constants.TABLE_NAME} (
                ${Constants.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${Constants.COLUMN_OPERATOR1} TEXT NOT NULL,
                ${Constants.COLUMN_OPERATOR2} TEXT NOT NULL,
                ${Constants.COLUMN_OPERATION} TEXT NOT NULL,
                ${Constants.COLUMN_METHOD} TEXT NOT NULL,
                ${Constants.COLUMN_RESULT} TEXT NOT NULL,
                ${Constants.COLUMN_TIMESTAMP} INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    // dacă schimbi DATABASE_VERSION: ștergi tabelul vechi și îl faci din nou
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_NAME}")
        onCreate(db)
    }

    // scrie un rând nou
    fun insertOperation(operator1: String, operator2: String, operation: String,
                        method: String, result: String): Long {
        val values = ContentValues().apply {
            put(Constants.COLUMN_OPERATOR1, operator1)
            put(Constants.COLUMN_OPERATOR2, operator2)
            put(Constants.COLUMN_OPERATION, operation)
            put(Constants.COLUMN_METHOD, method)
            put(Constants.COLUMN_RESULT, result)
            put(Constants.COLUMN_TIMESTAMP, System.currentTimeMillis())
        }
        return writableDatabase.insert(Constants.TABLE_NAME, null, values)
    }

    // citește toate rândurile, cele mai noi primele
    fun getAllOperations(): List<OperationRecord> {
        val operations = mutableListOf<OperationRecord>()
        val cursor = readableDatabase.query(
            Constants.TABLE_NAME,
            null, null, null, null, null,
            "${Constants.COLUMN_TIMESTAMP} DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                operations.add(
                    OperationRecord(
                        id = it.getLong(it.getColumnIndexOrThrow(Constants.COLUMN_ID)),
                        operator1 = it.getString(it.getColumnIndexOrThrow(Constants.COLUMN_OPERATOR1)),
                        operator2 = it.getString(it.getColumnIndexOrThrow(Constants.COLUMN_OPERATOR2)),
                        operation = it.getString(it.getColumnIndexOrThrow(Constants.COLUMN_OPERATION)),
                        method = it.getString(it.getColumnIndexOrThrow(Constants.COLUMN_METHOD)),
                        result = it.getString(it.getColumnIndexOrThrow(Constants.COLUMN_RESULT)),
                        timestamp = it.getLong(it.getColumnIndexOrThrow(Constants.COLUMN_TIMESTAMP))
                    )
                )
            }
        }
        return operations
    }
}