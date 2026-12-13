package scoremate.store

import app.cash.sqldelight.db.SqlDriver
import scoremate.store.db.ScoreMateDatabase

/** The file name of the offline Space's database on the device. */
const val DATABASE_NAME = "scoremate.db"

/** Opens the database on [driver]; the driver creates or migrates the schema. */
fun scoreMateDatabase(driver: SqlDriver): ScoreMateDatabase = ScoreMateDatabase(driver)
