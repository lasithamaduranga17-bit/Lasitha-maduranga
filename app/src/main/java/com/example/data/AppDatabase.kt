package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AgentAccount::class,
        Customer::class,
        CallRecord::class,
        AppointmentRecord::class,
        VisitRecord::class,
        QuotationRecord::class,
        ProposalRecord::class,
        FollowUpRecord::class,
        AcceptedPolicyRecord::class,
        AlertReport::class,
        AppUpdateNotice::class,
        IncomePlanHeader::class,
        IncomePlanEntry::class,
        DailyReviewSummary::class,
        DailyActivityCell::class,
        CustomHoliday::class,
        PremiumPolicy::class,
        PremiumPayment::class,
        SyncQueueItem::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS income_plan_headers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        agentId INTEGER NOT NULL,
                        year INTEGER NOT NULL,
                        month INTEGER NOT NULL,
                        currentIncome REAL NOT NULL,
                        plannedLabelA TEXT NOT NULL,
                        plannedAmountA REAL NOT NULL,
                        plannedLabelB TEXT NOT NULL,
                        plannedAmountB REAL NOT NULL,
                        actualIncome REAL NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_income_plan_headers_agentId_year_month ON income_plan_headers (agentId, year, month)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS income_plan_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        agentId INTEGER NOT NULL,
                        year INTEGER NOT NULL,
                        month INTEGER NOT NULL,
                        metricKey TEXT NOT NULL,
                        monthPlan REAL NOT NULL,
                        w1Plan REAL NOT NULL,
                        w1Act REAL NOT NULL,
                        w2Plan REAL NOT NULL,
                        w2Act REAL NOT NULL,
                        w3Plan REAL NOT NULL,
                        w3Act REAL NOT NULL,
                        w4Plan REAL NOT NULL,
                        w4Act REAL NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_income_plan_entries_agentId_year_month_metricKey ON income_plan_entries (agentId, year, month, metricKey)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS daily_review_summaries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        agentId INTEGER NOT NULL,
                        year INTEGER NOT NULL,
                        month INTEGER NOT NULL,
                        plannerName TEXT NOT NULL,
                        anbpPlan REAL NOT NULL,
                        anbpAct REAL NOT NULL,
                        nopPlan REAL NOT NULL,
                        nopAct REAL NOT NULL,
                        fynPlan REAL NOT NULL,
                        fynAct REAL NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_daily_review_summaries_agentId_year_month ON daily_review_summaries (agentId, year, month)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS daily_activity_cells (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        agentId INTEGER NOT NULL,
                        year INTEGER NOT NULL,
                        month INTEGER NOT NULL,
                        activityKey TEXT NOT NULL,
                        day INTEGER NOT NULL,
                        count INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_daily_activity_cells_agentId_year_month_activityKey_day ON daily_activity_cells (agentId, year, month, activityKey, day)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_holidays (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dateKey TEXT NOT NULL,
                        year INTEGER NOT NULL,
                        month INTEGER NOT NULL,
                        day INTEGER NOT NULL,
                        name TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_custom_holidays_dateKey ON custom_holidays (dateKey)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS premium_policies (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        agentId INTEGER NOT NULL,
                        policyNo TEXT NOT NULL,
                        holderName TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        mode TEXT NOT NULL,
                        premiumAmount REAL NOT NULL,
                        startMonth INTEGER NOT NULL,
                        startYear INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_premium_policies_agentId ON premium_policies (agentId)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_premium_policies_policyNo ON premium_policies (policyNo)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS premium_payments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        policyId INTEGER NOT NULL,
                        agentId INTEGER NOT NULL,
                        year INTEGER NOT NULL,
                        month INTEGER NOT NULL,
                        paidAmount REAL NOT NULL,
                        paidDate TEXT NOT NULL,
                        note TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_premium_payments_policyId_year_month ON premium_payments (policyId, year, month)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_premium_payments_agentId_year ON premium_payments (agentId, year)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_queue (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        entityType TEXT NOT NULL,
                        entityId TEXT NOT NULL,
                        action TEXT NOT NULL,
                        summary TEXT NOT NULL,
                        status TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        syncedAt INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_sync_queue_status ON sync_queue (status)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_sync_queue_createdAt ON sync_queue (createdAt)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "agent_activity.db",
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
            }
        }
    }
}
