package com.bksd.sample.composeapp

import androidx.paging.PagingSource
import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.Transaction
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val position: Int,
)

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface ProductsDao {
    @Query("SELECT * FROM products ORDER BY position")
    fun pagingSource(): PagingSource<Int, ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun byId(id: Int): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(products: List<ProductEntity>) {
        clear()
        insertAll(products)
    }
}

@Database(entities = [ProductEntity::class], version = 1)
@ConstructedBy(ProductsDatabaseConstructor::class)
abstract class ProductsDatabase : RoomDatabase() {
    abstract fun products(): ProductsDao
}

@Suppress("KotlinNoActualForExpect")
expect object ProductsDatabaseConstructor : RoomDatabaseConstructor<ProductsDatabase> {
    override fun initialize(): ProductsDatabase
}
