package com.moazaziz.raseed.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.moazaziz.raseed.data.dao.CustomerDao;
import com.moazaziz.raseed.data.dao.ExpenseDao;
import com.moazaziz.raseed.data.dao.ItemDao;
import com.moazaziz.raseed.data.dao.SaleDao;
import com.moazaziz.raseed.data.dao.TransactionDao;
import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Expense;
import com.moazaziz.raseed.data.model.Item;
import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.Transaction;

import net.sqlcipher.database.SQLiteDatabase;
import net.sqlcipher.database.SupportFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Customer.class, Transaction.class, Item.class,
                Sale.class, Expense.class},
        version = 18,
        exportSchema = true
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "balancex_database";
    private static volatile AppDatabase INSTANCE;

    private static final String DB_PASS = "BX@2026#S3cur3!";

    public static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract CustomerDao customerDao();
    public abstract TransactionDao transactionDao();
    public abstract ItemDao itemDao();
    public abstract SaleDao saleDao();
    public abstract ExpenseDao expenseDao();

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `items` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`name` TEXT NOT NULL, " +
                            "`created_at` INTEGER NOT NULL)");
            database.execSQL(
                    "ALTER TABLE `transactions` ADD COLUMN `itemId` INTEGER");
            database.execSQL(
                    "ALTER TABLE `transactions` ADD COLUMN `item_name_snapshot` TEXT");
        }
    };

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
        }
    };

    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE `transactions` ADD COLUMN `is_paid` INTEGER NOT NULL DEFAULT 0");
            database.execSQL(
                    "UPDATE `transactions` SET `is_paid` = 1 WHERE `type` = 'PAYMENT'");
        }
    };

    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `sales` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`product_name` TEXT NOT NULL, " +
                            "`quantity` REAL NOT NULL, " +
                            "`unit_price` REAL NOT NULL, " +
                            "`total_price` REAL NOT NULL, " +
                            "`sale_type` TEXT NOT NULL, " +
                            "`payment_type` TEXT NOT NULL, " +
                            "`customerId` INTEGER, " +
                            "`customer_name_snapshot` TEXT, " +
                            "`note` TEXT, " +
                            "`date` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE SET NULL)");
            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sales_customerId` " +
                            "ON `sales`(`customerId`)");
        }
    };

    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE `items` ADD COLUMN `icon` TEXT");
        }
    };

    static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE `customers` ADD COLUMN `customer_type` TEXT");
        }
    };

    static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `visits` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`customer_id` INTEGER NOT NULL, " +
                            "`customer_name` TEXT, " +
                            "`item_id` INTEGER, " +
                            "`item_name` TEXT, " +
                            "`timestamp` INTEGER NOT NULL, " +
                            "`note` TEXT)");
        }
    };

    static final Migration MIGRATION_8_9 = new Migration(8, 9) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE `transactions` ADD COLUMN `image_path` TEXT");
        }
    };

    static final Migration MIGRATION_9_10 = new Migration(9, 10) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `device_photos` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`customer_id` INTEGER NOT NULL, " +
                            "`customer_name` TEXT, " +
                            "`item_id` INTEGER, " +
                            "`item_name` TEXT, " +
                            "`image_path` TEXT, " +
                            "`note` TEXT, " +
                            "`timestamp` INTEGER NOT NULL)");
        }
    };

    static final Migration MIGRATION_10_11 = new Migration(10, 11) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            try {
                database.execSQL(
                        "ALTER TABLE `device_photos` ADD COLUMN `item_id` INTEGER");
            } catch (Exception ignored) {
            }
            try {
                database.execSQL(
                        "ALTER TABLE `device_photos` ADD COLUMN `item_name` TEXT");
            } catch (Exception ignored) {
            }
        }
    };

    static final Migration MIGRATION_11_12 = new Migration(11, 12) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("DROP TABLE IF EXISTS `device_photos`");
        }
    };

    static final Migration MIGRATION_12_13 = new Migration(12, 13) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("DROP TABLE IF EXISTS `visits`");
        }
    };

    static final Migration MIGRATION_13_14 = new Migration(13, 14) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `customers_new` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`name` TEXT NOT NULL, " +
                            "`phone` TEXT, " +
                            "`created_at` INTEGER NOT NULL)");
            database.execSQL(
                    "INSERT INTO `customers_new` " +
                            "(id, name, phone, created_at) " +
                            "SELECT id, name, phone, created_at " +
                            "FROM `customers`");
            database.execSQL("DROP TABLE `customers`");
            database.execSQL(
                    "ALTER TABLE `customers_new` RENAME TO `customers`");
        }
    };

    static final Migration MIGRATION_14_15 = new Migration(14, 15) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `customer_auth` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`customerId` INTEGER NOT NULL, " +
                            "`phone` TEXT NOT NULL, " +
                            "`pin_hash` TEXT NOT NULL, " +
                            "`created_at` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)");
            database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                            "`index_customer_auth_customerId` " +
                            "ON `customer_auth`(`customerId`)");
            database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                            "`index_customer_auth_phone` " +
                            "ON `customer_auth`(`phone`)");
        }
    };

    static final Migration MIGRATION_15_16 = new Migration(15, 16) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("DROP TABLE IF EXISTS `customer_auth`");
        }
    };

    // إضافة حقول المخزون لجدول الأصناف
    static final Migration MIGRATION_16_17 = new Migration(16, 17) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE `items` ADD COLUMN `quantity` "
                            + "REAL NOT NULL DEFAULT 0");
            database.execSQL(
                    "ALTER TABLE `items` ADD COLUMN `purchase_price` "
                            + "REAL NOT NULL DEFAULT 0");
            database.execSQL(
                    "ALTER TABLE `items` ADD COLUMN `sale_price` "
                            + "REAL NOT NULL DEFAULT 0");
            database.execSQL(
                    "ALTER TABLE `items` ADD COLUMN `low_stock_threshold` "
                            + "REAL NOT NULL DEFAULT 0");
            database.execSQL(
                    "ALTER TABLE `items` ADD COLUMN `track_stock` "
                            + "INTEGER NOT NULL DEFAULT 0");
        }
    };

    // إضافة جدول المصروفات
    static final Migration MIGRATION_17_18 = new Migration(17, 18) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `expenses` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`title` TEXT NOT NULL, " +
                            "`amount` REAL NOT NULL, " +
                            "`category` TEXT NOT NULL, " +
                            "`note` TEXT, " +
                            "`date` INTEGER NOT NULL)");
        }
    };

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {

                    SQLiteDatabase.loadLibs(context);

                    byte[] passphrase = SQLiteDatabase
                            .getBytes(DB_PASS.toCharArray());
                    SupportFactory factory =
                            new SupportFactory(passphrase);

                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .openHelperFactory(factory)
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3,
                                    MIGRATION_3_4,
                                    MIGRATION_4_5,
                                    MIGRATION_5_6,
                                    MIGRATION_6_7,
                                    MIGRATION_7_8,
                                    MIGRATION_8_9,
                                    MIGRATION_9_10,
                                    MIGRATION_10_11,
                                    MIGRATION_11_12,
                                    MIGRATION_12_13,
                                    MIGRATION_13_14,
                                    MIGRATION_14_15,
                                    MIGRATION_15_16,
                                    MIGRATION_16_17,
                                    MIGRATION_17_18)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
