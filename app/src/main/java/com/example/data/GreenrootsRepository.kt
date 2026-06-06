package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class GreenrootsRepository(context: Context) {
    
    // --- 1. Database Setup ---
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "greenroots_database"
    ).fallbackToDestructiveMigration().build()
    
    // DAOs
    private val gardenPlantDao = db.gardenPlantDao()
    private val cartDao = db.cartDao()
    private val bookingDao = db.bookingDao()
    private val loyaltyDao = db.loyaltyDao()

    // --- 2. Live Data Streams ---
    val gardenPlants: Flow<List<GardenPlant>> = gardenPlantDao.getAllPlants()
    val cartItems: Flow<List<CartItem>> = cartDao.getCartItems()
    val bookings: Flow<List<WorkshopBooking>> = bookingDao.getAllBookings()
    val loyaltyProfile: Flow<LoyaltyProfile> = loyaltyDao.getLoyaltyProfile().map { profile ->
        profile ?: LoyaltyProfile(id = 1, points = 180, tier = "Green Member", referrals = 1, challengesCompleted = 2)
    }

    // --- 3. Database Operations ---

    // -- Garden Planner --
    suspend fun addPlantToGarden(name: String, plantId: String, x: Float, y: Float) {
        val newPlant = GardenPlant(
            name = name,
            plantId = plantId,
            posX = x,
            posY = y,
            sizeMultiplier = 1.0f
        )
        gardenPlantDao.insertPlant(newPlant)
    }

    suspend fun updateGardenPlant(plant: GardenPlant) {
        gardenPlantDao.updatePlant(plant)
    }

    suspend fun deleteGardenPlant(id: Int) {
        gardenPlantDao.deletePlant(id)
    }

    suspend fun clearGarden() {
        gardenPlantDao.clearGarden()
    }

    // -- E-Commerce Cart --
    suspend fun addToCart(item: ProductItem) {
        val existing = cartItems.map { list -> list.find { it.id == item.id } }.firstOrNull()
        if (existing != null) {
            cartDao.addToCart(existing.copy(quantity = existing.quantity + 1))
        } else {
            cartDao.addToCart(
                CartItem(
                    id = item.id,
                    name = item.name,
                    price = item.price,
                    quantity = 1,
                    category = item.category,
                    imageUrl = item.imageUrl
                )
            )
        }
    }

    suspend fun addPlantToCart(item: PlantItem) {
        val existing = cartItems.map { list -> list.find { it.id == item.id } }.firstOrNull()
        if (existing != null) {
            cartDao.addToCart(existing.copy(quantity = existing.quantity + 1))
        } else {
            cartDao.addToCart(
                CartItem(
                    id = item.id,
                    name = item.name,
                    price = item.price,
                    quantity = 1,
                    category = "Plants",
                    imageUrl = item.imageUrl
                )
            )
        }
    }

    suspend fun removeOneFromCart(id: String) {
        val items = cartItems.map { list -> list.find { it.id == id } }.firstOrNull()
        if (items != null) {
            if (items.quantity > 1) {
                cartDao.addToCart(items.copy(quantity = items.quantity - 1))
            } else {
                cartDao.removeFromCart(id)
            }
        }
    }

    suspend fun removeFromCartFully(id: String) {
        cartDao.removeFromCart(id)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    /**
     * Executes purchase of cart contents, converting raw spend into points,
     * recalculating and upgrading the user's loyalty tier.
     */
    suspend fun checkoutCart() {
        val itemsInCart = cartItems.map { it }.firstOrNull() ?: emptyList()
        if (itemsInCart.isEmpty()) return
        
        val totalCost = itemsInCart.sumOf { it.price * it.quantity }
        val pointsEarned = (totalCost * 0.1).toInt().coerceAtLeast(10) // 10% cashpoint conversion
        
        // Load, award and update Profile
        val currentProfile = loyaltyProfile.map { it }.firstOrNull() ?: LoyaltyProfile()
        val updatedPoints = currentProfile.points + pointsEarned
        val updatedTier = calculateTier(updatedPoints)
        
        val newProfile = currentProfile.copy(
            points = updatedPoints,
            tier = updatedTier,
            challengesCompleted = currentProfile.challengesCompleted + 1
        )
        
        loyaltyDao.saveProfile(newProfile)
        cartDao.clearCart()
    }

    // -- Workshops Booking --
    suspend fun bookWorkshop(title: String, dateStr: String, slotTime: String, price: Double, pointsReward: Int) {
        val booking = WorkshopBooking(
            eventId = "evt_${System.currentTimeMillis()}",
            title = title,
            dateStr = dateStr,
            slotTime = slotTime,
            price = price,
            pointsReward = pointsReward
        )
        bookingDao.makeBooking(booking)

        // Award booking loyalty points immediately
        val currentProfile = loyaltyProfile.map { it }.firstOrNull() ?: LoyaltyProfile()
        val updatedPoints = currentProfile.points + pointsReward
        val updatedProfile = currentProfile.copy(
            points = updatedPoints,
            tier = calculateTier(updatedPoints)
        )
        loyaltyDao.saveProfile(updatedProfile)
    }

    suspend fun cancelBooking(id: Int, pointsToDeduct: Int) {
        bookingDao.cancelBooking(id)
        
        // Revoke points
        val currentProfile = loyaltyProfile.map { it }.firstOrNull() ?: LoyaltyProfile()
        val updatedPoints = (currentProfile.points - pointsToDeduct).coerceAtLeast(0)
        val updatedProfile = currentProfile.copy(
            points = updatedPoints,
            tier = calculateTier(updatedPoints)
        )
        loyaltyDao.saveProfile(updatedProfile)
    }

    // -- Café Order --
    suspend fun purchaseCafeItem(item: CafeItem) {
        // Award points for dining
        val currentProfile = loyaltyProfile.map { it }.firstOrNull() ?: LoyaltyProfile()
        val updatedPoints = currentProfile.points + item.pointsReward
        val updatedProfile = currentProfile.copy(
            points = updatedPoints,
            tier = calculateTier(updatedPoints)
        )
        loyaltyDao.saveProfile(updatedProfile)
    }

    // -- Gardening Referral Challenge --
    suspend fun referFriend() {
        val currentProfile = loyaltyProfile.map { it }.firstOrNull() ?: LoyaltyProfile()
        val updatedPoints = currentProfile.points + 50 // 50 pts reward
        val updatedProfile = currentProfile.copy(
            points = updatedPoints,
            referrals = currentProfile.referrals + 1,
            tier = calculateTier(updatedPoints)
        )
        loyaltyDao.saveProfile(updatedProfile)
    }

    private fun calculateTier(points: Int): String {
        return when {
            points >= 500 -> "Platinum Grower"
            points >= 250 -> "Gold Gardener"
            else -> "Green Member"
        }
    }
}
