package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- 1. Entities ---

@Entity(tableName = "garden_plants")
data class GardenPlant(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val plantId: String,
    val posX: Float,
    val posY: Float,
    val sizeMultiplier: Float = 1.0f,
    val plantedTimestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val id: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val category: String,
    val imageUrl: String
)

@Entity(tableName = "workshop_bookings")
data class WorkshopBooking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventId: String,
    val title: String,
    val dateStr: String,
    val slotTime: String,
    val price: Double,
    val pointsReward: Int,
    val attendeeName: String = "Tom"
)

@Entity(tableName = "loyalty_profile")
data class LoyaltyProfile(
    @PrimaryKey val id: Int = 1,
    val points: Int = 150,
    val tier: String = "Green Member", // Green Member, Gold Gardener, Platinum Grower
    val referrals: Int = 0,
    val challengesCompleted: Int = 0
)

// --- 2. DAOs ---

@Dao
interface GardenPlantDao {
    @Query("SELECT * FROM garden_plants ORDER BY plantedTimestamp DESC")
    fun getAllPlants(): Flow<List<GardenPlant>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlant(plant: GardenPlant)

    @Update
    suspend fun updatePlant(plant: GardenPlant)

    @Query("DELETE FROM garden_plants WHERE id = :id")
    suspend fun deletePlant(id: Int)

    @Query("DELETE FROM garden_plants")
    suspend fun clearGarden()
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCart(item: CartItem)

    @Update
    suspend fun updateCartItem(item: CartItem)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun removeFromCart(id: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM workshop_bookings ORDER BY id DESC")
    fun getAllBookings(): Flow<List<WorkshopBooking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun makeBooking(booking: WorkshopBooking)

    @Query("DELETE FROM workshop_bookings WHERE id = :id")
    suspend fun cancelBooking(id: Int)
}

@Dao
interface LoyaltyDao {
    @Query("SELECT * FROM loyalty_profile WHERE id = 1")
    fun getLoyaltyProfile(): Flow<LoyaltyProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: LoyaltyProfile)
}

// --- 3. AppDatabase ---

@Database(
    entities = [GardenPlant::class, CartItem::class, WorkshopBooking::class, LoyaltyProfile::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gardenPlantDao(): GardenPlantDao
    abstract fun cartDao(): CartDao
    abstract fun bookingDao(): BookingDao
    abstract fun loyaltyDao(): LoyaltyDao
}
