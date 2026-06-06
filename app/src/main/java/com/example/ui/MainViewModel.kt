package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GreenrootsRepository(application)

    // --- Core Reactive Streams from DB ---
    val gardenPlants: StateFlow<List<GardenPlant>> = repository.gardenPlants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<WorkshopBooking>> = repository.bookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loyaltyProfile: StateFlow<LoyaltyProfile> = repository.loyaltyProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoyaltyProfile())

    // --- UI Navigation State ---
    var currentTab by mutableStateOf("Home") // Options: Home, Catalogue, Planner, ID & AI, Loyalty & Café, Bookings, Locator, Dashboard

    // --- Search & Filtering States ---
    var plantSearchQuery by mutableStateOf("")
    var plantSunlightFilter by mutableStateOf("All") // All, Full Sun, Partial Shade, Indirect Light, Low to Bright Indirect
    var productSearchQuery by mutableStateOf("")
    var productCategoryFilter by mutableStateOf("All") // All, Tools, Compost, Furniture, Seasonal, BBQ, Garden Supplies, Outdoor Living

    // --- Selected Store for Inventory/Details ---
    var selectedStore by mutableStateOf(StaticData.stores.first())

    // --- AI Chat Assistant State ---
    var chatMessages by mutableStateOf<List<Pair<String, Boolean>>>(
        listOf(
            "Welcome, Tom! I am your Greenroots RHS assistant. Ask me how to prune roses, handle cold frost, or adjust compost acidity!" to false
        )
    )
    var activeChatInput by mutableStateOf("")
    var isAILoading by mutableStateOf(false)

    // --- Plant Identification Screen States ---
    var plantIDResult by mutableStateOf<String?>(null)
    var isIDLoading by mutableStateOf(false)
    var selectedSamplePhotoIndex by mutableStateOf(-1) // for simulating Camera upload with gorgeous high-quality stock plant photos
    var cameraFlashActive by mutableStateOf(false)

    // --- Digital Garden Planner States ---
    var selectedPlannerPlantId by mutableStateOf("plant_lavender")
    var simulatedGrowthYears by mutableStateOf(0) // 0 to 5 years simulation
    var plannerSoilType by mutableStateOf("Humus") // Clay, Humus, Acidic, Well-drained
    var plannerSunlightMode by mutableStateOf("Normal") // Scorching, Normal, Shaded

    // --- Trade Account States ---
    var isTradeVerified by mutableStateOf(false)
    var tradeCompanyName by mutableStateOf("")
    var tradeLicenseId by mutableStateOf("")

    // --- Café States ---
    var caféOrderSuccessMsg by mutableStateOf<String?>(null)
    var reservedTableNum by mutableStateOf<Int?>(null)
    var reservedTimeSlot by mutableStateOf<String?>(null)

    // --- Store Manager Dashboard States ---
    var dashboardMockPriceMultiplier by mutableStateOf(1.0f)
    var managerRestockToast by mutableStateOf<String?>(null)

    // --- 4. Business Logic Interactions ---

    // -- Garden Planner placement --
    fun placePlantInGarden(x: Float, y: Float) {
        val plantCatalog = StaticData.plants.find { it.id == selectedPlannerPlantId } ?: return
        viewModelScope.launch {
            repository.addPlantToGarden(plantCatalog.name, plantCatalog.id, x, y)
        }
    }

    fun deleteGardenPlant(id: Int) {
        viewModelScope.launch {
            repository.deleteGardenPlant(id)
        }
    }

    fun clearGardenPlanner() {
        viewModelScope.launch {
            repository.clearGarden()
        }
    }

    // -- Commerce Add/Remove Actions --
    fun addProductToCart(product: ProductItem) {
        viewModelScope.launch {
            repository.addToCart(product)
        }
    }

    fun addPlantToCart(plant: PlantItem) {
        viewModelScope.launch {
            repository.addPlantToCart(plant)
        }
    }

    fun removeOneFromCart(id: String) {
        viewModelScope.launch {
            repository.removeOneFromCart(id)
        }
    }

    fun deleteCartItem(id: String) {
        viewModelScope.launch {
            repository.removeFromCartFully(id)
        }
    }

    fun executeCheckout() {
        viewModelScope.launch {
            repository.checkoutCart()
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // -- Workshops & Event Management --
    fun reserveWorkshop(title: String, date: String, slotTime: String, price: Double, points: Int) {
        viewModelScope.launch {
            repository.bookWorkshop(title, date, slotTime, price, points)
        }
    }

    fun cancelWorkshopBooking(bookingId: Int, points: Int) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId, points)
        }
    }

    // -- Loyalty Challenge & Referrals --
    fun inviteReferral() {
        viewModelScope.launch {
            repository.referFriend()
        }
    }

    // -- Café refresh orders --
    fun orderCaféItem(item: CafeItem) {
        viewModelScope.launch {
            repository.purchaseCafeItem(item)
            caféOrderSuccessMsg = "Succesfully ordered ${item.name}! +${item.pointsReward} Points credited to Greenroots card!"
        }
    }

    fun reserveCafeTable(tableNo: Int, time: String) {
        reservedTableNum = tableNo
        reservedTimeSlot = time
    }

    // -- Gardening Assistant Chat integration --
    fun sendAssistantMessage() {
        val msg = activeChatInput.trim()
        if (msg.isEmpty()) return
        
        val updatedHistory = chatMessages + (msg to true)
        chatMessages = updatedHistory
        activeChatInput = ""
        isAILoading = true

        viewModelScope.launch {
            try {
                // Call actual Gemini direct REST request or fallback simulated model output
                val response = GeminiService.chatWithAssistant(
                    history = updatedHistory.dropLast(1),
                    userMsg = msg
                )
                chatMessages = chatMessages + (response to false)
            } catch (e: Exception) {
                Log.e("MainViewModel", "AI Chat dispatch failed", e)
                chatMessages = chatMessages + ("Garden engine is adapting. Please double-check network coordinates." to false)
            } finally {
                isAILoading = false
            }
        }
    }

    // -- Plant Identification Dispatcher --
    fun runPlantIdentification(bitmap: Bitmap) {
        isIDLoading = true
        plantIDResult = null
        
        viewModelScope.launch {
            try {
                val b64 = GeminiService.bitmapToBase64(bitmap)
                val analysisText = GeminiService.identifyPlant(
                    base64Image = b64,
                    prompt = "Identify this plant or grass. List name, hardiness, water parameters, soil guidelines, and dynamic gardening advice."
                )
                plantIDResult = analysisText
            } catch (e: Exception) {
                plantIDResult = "Horticultural analysis timed out. Lavender specimen simulated."
            } finally {
                isIDLoading = false
            }
        }
    }

    // -- Trade application --
    fun submitTradeVerification(company: String, license: String) {
        if (company.isNotEmpty() && license.isNotEmpty()) {
            tradeCompanyName = company
            tradeLicenseId = license
            isTradeVerified = true
        }
    }

    // -- Store locator helper --
    fun selectBranchStore(storeId: String) {
        val found = StaticData.stores.find { it.id == storeId }
        if (found != null) {
            selectedStore = found
        }
    }
}
