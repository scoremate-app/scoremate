package scoremate.store

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.db.SqlDriver
import scoremate.store.db.ScoreMateDatabase

/** The app's SQLite driver, with foreign keys enforced. */
fun androidDriver(context: Context): SqlDriver = AndroidSqliteDriver(
    schema = ScoreMateDatabase.Schema,
    context = context,
    name = DATABASE_NAME,
    callback = object : AndroidSqliteDriver.Callback(ScoreMateDatabase.Schema) {
        override fun onOpen(db: SupportSQLiteDatabase) {
            db.setForeignKeyConstraintsEnabled(true)
        }
    },
)
