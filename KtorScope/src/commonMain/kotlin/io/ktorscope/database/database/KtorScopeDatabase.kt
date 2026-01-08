package io.ktorscope.database.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import io.ktorscope.database.convertors.HttpLogConvertor
import io.ktorscope.database.dao.HttpLogDao
import io.ktorscope.database.entity.HttpLogEntity

@Database(
    entities = [
        HttpLogEntity::class,
    ],
    version = 1,
)
@TypeConverters(
    HttpLogConvertor::class
)
@ConstructedBy(KtorScopeDatabaseCreator::class)
abstract class KtorScopeDatabase : RoomDatabase() {
    abstract fun httpLodDao(): HttpLogDao
}


@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object KtorScopeDatabaseCreator : RoomDatabaseConstructor<KtorScopeDatabase> {
    override fun initialize(): KtorScopeDatabase
}
