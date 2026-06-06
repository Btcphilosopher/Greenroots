package com.example.ui

import com.example.ui.theme.*
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import kotlinx.coroutines.launch
import java.net.URL
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUi(viewModel: MainViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val cart by viewModel.cartItems.collectAsState()
    val loyalty by viewModel.loyaltyProfile.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val gardenPlants by viewModel.gardenPlants.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp)
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = (if (viewModel.selectedStore.name.contains(" - ")) viewModel.selectedStore.name.substringBefore(" - ") else viewModel.selectedStore.name).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "GREENROOTS",
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.testTag("app_title")
                            )
                        }
                        
                        // Active Member Loyalty Tier Quick badge styled as circular profile icon
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { viewModel.currentTab = "Loyalty & Café" }
                                .testTag("loyalty_badge_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "👤",
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            // Elegant scrolling utility bottom bar containing all 8 distinct requested tabs for GREENROOTS 2030
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        "Home" to Icons.Default.Home,
                        "Catalogue" to Icons.Default.Nature,
                        "Planner" to Icons.Default.GridOn,
                        "ID & AI" to Icons.Default.Psychology,
                        "Loyalty & Café" to Icons.Default.LocalCafe,
                        "Bookings" to Icons.Default.Event,
                        "Locator" to Icons.Default.AddLocationAlt,
                        "Dashboard" to Icons.Default.LineAxis
                    )
                    
                    items(tabs) { (tabName, icon) ->
                        val isSelected = viewModel.currentTab == tabName
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.currentTab = tabName },
                            label = { Text(text = tabName, fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tabName,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("nav_tab_$tabName")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Screen router state machine
            AnimatedContent(
                targetState = viewModel.currentTab,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150)))
                },
                label = "ScreenTransition"
            ) { tab ->
                when (tab) {
                    "Home" -> HomeScreen(viewModel, loyalty, bookings)
                    "Catalogue" -> CatalogueScreen(viewModel, cart)
                    "Planner" -> PlannerScreen(viewModel, gardenPlants)
                    "ID & AI" -> IdAndAiScreen(viewModel)
                    "Loyalty & Café" -> LoyaltyAndCafeScreen(viewModel, loyalty)
                    "Bookings" -> BookingsScreen(viewModel, bookings)
                    "Locator" -> LocatorScreen(viewModel)
                    "Dashboard" -> DashboardTradeScreen(viewModel)
                    else -> HomeScreen(viewModel, loyalty, bookings)
                }
            }
        }
    }
}

// ==================== 1. HOME SCREEN ====================
@Composable
fun HomeScreen(viewModel: MainViewModel, loyalty: LoyaltyProfile, bookings: List<WorkshopBooking>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Seasonal Highlight Giant Editorial Hero Section (March Edition)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                // Radial accent backdrop matching bg-[radial-gradient(...)]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val gradient = Brush.radialGradient(
                                colors = listOf(Color(0xFFA7C957).copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(size.width, 0f),
                                radius = size.width * 0.95f
                            )
                            drawRect(brush = gradient)
                        }
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFA7C957), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "MARCH EDITION",
                                color = Color(0xFF1B4332),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = "Vol. 12",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text(
                        text = "The Spring\nAwakening",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black,
                        lineHeight = 36.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Pruning, prep, and the priority perennials for your 2030 eco-garden.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.widthIn(max = 240.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = { viewModel.currentTab = "Catalogue" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(50.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(text = "Read Journal", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                // Floating glassmorphic camera badge at the top-right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .size(56.dp)
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .clickable { viewModel.currentTab = "ID & AI" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "📸", fontSize = 24.sp)
                }
            }
        }

        // Quick Insights Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Loyalty Card — Terracotta (#E07A5F)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    shape = RoundedCornerShape(32.dp),
                    onClick = { viewModel.currentTab = "Loyalty & Café" }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LOYALTY",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Text(text = "✨", fontSize = 18.sp)
                        }
                        
                        Column {
                            Text(
                                text = when {
                                    loyalty.points >= 500 -> "Platinum"
                                    loyalty.points >= 200 -> "Gold"
                                    else -> "Silver"
                                },
                                color = Color.White,
                                fontSize = 28.sp,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Bold
                            )
                            
                            val nextTierPoints = when {
                                loyalty.points >= 500 -> 1000
                                loyalty.points >= 200 -> 500
                                else -> 200
                            }
                            val progress = (loyalty.points.toFloat() / nextTierPoints.toFloat()).coerceIn(0.0f, 1.0f)
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            // Beautiful custom progress slider tracking points
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(Color.Black.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progress)
                                        .background(Color.White, CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${nextTierPoints - loyalty.points} PTS TO PLATINUM",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                // Calendar Task Card (Elegant White/Ivory Card)
                val nextBooking = bookings.firstOrNull()
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(32.dp),
                    border = BorderStroke(1.dp, Color(0xFFECEBE4)),
                    onClick = { viewModel.currentTab = "Bookings" }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CALENDAR",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                            )
                        }
                        
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = nextBooking?.let { "At ${it.slotTime}" } ?: "Sunday, 24th",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = nextBooking?.title ?: "Protect\nRoses",
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 20.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = nextBooking?.let { "Points: +${it.pointsReward}" } ?: "Frost expected 2°C",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Seasonal Reminder Bar (Recommended for your zone)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(24.dp),
                onClick = { viewModel.currentTab = "Planner" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFA7C957), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🌱", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Recommended for your zone",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Evergreen Oak, Native Hornbeam, Iris...",
                            color = Color.White.copy(alpha = 0.7f),
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "→",
                        color = Color.White,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
        }

        // Weather Advisory Warning Bar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AcUnit,
                        contentDescription = "Frost Alert",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Horticultural Frost Advisory",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "A late night temperature dip of -1°C is expected. Shift domestic calatheas inside & shroud outdoor standard palms with organic fleece wraps.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Store locator quick preview card
        item {
            Text(text = "Your Local Garden Centre", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color(0xFFECEBE4)),
                onClick = { viewModel.currentTab = "Locator" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Loc", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = viewModel.selectedStore.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Text(text = viewModel.selectedStore.address, fontSize = 11.sp, color = Color.Gray)
                        Text(text = "Hours Today: ${viewModel.selectedStore.hours}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (viewModel.selectedStore.hasCafe) AssistChip(onClick = {}, label = { Text("Café", fontSize = 10.sp) }, leadingIcon = { Icon(Icons.Default.Coffee, "", Modifier.size(12.dp)) })
                            if (viewModel.selectedStore.hasAquatics) AssistChip(onClick = {}, label = { Text("Aquatics", fontSize = 10.sp) })
                            if (viewModel.selectedStore.hasFurniture) AssistChip(onClick = {}, label = { Text("Furniture", fontSize = 10.sp) })
                        }
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Go Stores", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Seasonal Gardening Calendar Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Personalised Spring Checklist",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "See All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.clickable { viewModel.currentTab = "ID & AI" }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            StaticData.seasonalTasks.filter { it.season == "Spring" }.forEach { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFECEBE4), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    var completed by remember { mutableStateOf(false) }
                    IconButton(onClick = { completed = !completed }) {
                        Icon(
                            imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = "Check task",
                            tint = if (completed) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = task.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            style = if (completed) LocalTextStyle.current.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough, color = Color.Gray) else LocalTextStyle.current
                        )
                        Text(text = task.description, fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Promotions Slider row
        item {
            Text(text = "Current Garden Promotions", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val promos = listOf(
                    "20% OFF David Austin Gertrude Jekyll Roses" to "plant_englishrose",
                    "3-For-2 Peat-Free Organic Multi-Purpose Compost" to "prod_compost",
                    "Buy Smart Soil Probe & earn Double loyalty points" to "prod_smart_sensor"
                )
                items(promos) { (caption, refId) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .width(180.dp)
                            .height(100.dp),
                        onClick = { viewModel.currentTab = "Catalogue" }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = caption, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Text(text = "Exchanges open >", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}


// ==================== 2. CATALOGUE MODULE SCREEN ====================
@Composable
fun CatalogueScreen(viewModel: MainViewModel, cart: List<CartItem>) {
    var activeCategory by remember { mutableStateOf("Plants") } // Plants, Supplies, Living, Rare
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search & Category Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = if (activeCategory == "Plants") viewModel.plantSearchQuery else viewModel.productSearchQuery,
                onValueChange = { 
                    if (activeCategory == "Plants") viewModel.plantSearchQuery = it else viewModel.productSearchQuery = it 
                },
                placeholder = { Text("Search catalog...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("catalog_search_bar")
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Cart badge indicator trigger
            Box {
                IconButton(
                    onClick = { /* Implemented fully below inline as details sliding drawer */ },
                    modifier = Modifier.testTag("cart_indicator_badge")
                ) {
                    Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = "Cart", tint = MaterialTheme.colorScheme.primary)
                }
                if (cart.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(MaterialTheme.colorScheme.error, CircleShape)
                            .align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = cart.sumOf { it.quantity }.toString(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        // Segments Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categories = listOf("Plants", "Supplies", "Living", "Rare")
            categories.forEach { cat ->
                val selected = activeCategory == cat
                ElevatedFilterChip(
                    selected = selected,
                    onClick = { activeCategory = cat },
                    label = { Text(cat, fontSize = 12.sp) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        // Dynamic filters based on active catalogs
        if (activeCategory == "Plants") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Filter Sunlight:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                val sunglasses = listOf("All", "Full Sun", "Partial Shade", "Indirect Light")
                LazyRow {
                    items(sunglasses) { sun ->
                        val active = viewModel.plantSunlightFilter == sun
                        InputChip(
                            selected = active,
                            onClick = { viewModel.plantSunlightFilter = sun },
                            label = { Text(sun, fontSize = 10.sp) },
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }
        }
        
        // Live items catalog grid list
        Box(modifier = Modifier.weight(1f)) {
            if (activeCategory == "Plants" || activeCategory == "Rare") {
                val list = StaticData.plants.filter {
                    val isRare = it.name.contains("Rare")
                    val matchCat = if (activeCategory == "Rare") isRare else !isRare
                    val matchSearch = it.name.lowercase().contains(viewModel.plantSearchQuery.lowercase()) ||
                                      it.botanicalName.lowercase().contains(viewModel.plantSearchQuery.lowercase())
                    val matchSun = if (viewModel.plantSunlightFilter == "All") true else it.sunlight.contains(viewModel.plantSunlightFilter)
                    matchCat && matchSearch && matchSun
                }
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list) { plant ->
                        PlantGridCard(plant, onAddToCart = { viewModel.addPlantToCart(plant) })
                    }
                }
            } else {
                val mapCat = if (activeCategory == "Supplies") "Garden Supplies" else "Outdoor Living"
                val list = StaticData.products.filter {
                    it.category == mapCat &&
                    it.name.lowercase().contains(viewModel.productSearchQuery.lowercase())
                }
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list) { prod ->
                        ProductGridCard(prod, onAddToCart = { viewModel.addProductToCart(prod) })
                    }
                }
            }
        }
        
        // Embedded slide-up Shopping Cart section if items exist
        if (cart.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your Greenroots Cart (${cart.sumOf { it.quantity }} items)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { viewModel.clearCart() }) {
                            Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Clear", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                    
                    // Simple summary list
                    cart.take(2).forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "${item.quantity}x ${item.name}", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(text = "£${"%.2f".format(item.price * item.quantity)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (cart.size > 2) {
                        Text(text = "...and ${cart.size - 2} more items in cart", fontSize = 9.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                    
                    val total = cart.sumOf { it.price * it.quantity }
                    val estPoints = (total * 0.1).toInt().coerceAtLeast(10)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Total Price: £${"%.2f".format(total)}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Rewards earned here: +$estPoints PTS", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                        }
                        
                        Button(
                            onClick = { viewModel.executeCheckout() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("checkout_button")
                        ) {
                            Text("Secure Pay", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlantGridCard(plant: PlantItem, onAddToCart: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                AsyncImage(
                    model = plant.imageUrl,
                    contentDescription = plant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Price label tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                ) {
                    Text(
                        text = "£${"%.2f".format(plant.price)}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = plant.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = plant.botanicalName, fontStyle = FontStyle.Italic, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                
                // Specifications info list
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "☀ ${plant.sunlight} | 🪨 ${plant.soil}", fontSize = 9.sp, color = Color.DarkGray)
                Text(text = "⚕ Hardiness: ${plant.hardiness}", fontSize = 9.sp, color = Color.DarkGray)
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stock: ${plant.stockLevel}",
                        fontSize = 10.sp,
                        color = if (plant.stockLevel < 15) MaterialTheme.colorScheme.error else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    
                    IconButton(
                        onClick = onAddToCart,
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add to Order", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProductGridCard(prod: ProductItem, onAddToCart: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                AsyncImage(
                    model = prod.imageUrl,
                    contentDescription = prod.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(4.dp))
                ) {
                    Text(
                        text = "£${"%.2f".format(prod.price)}",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = prod.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = prod.category, fontSize = 10.sp, color = Color.Gray)
                Text(text = prod.description, fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = Color.DarkGray)
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⭐ ${prod.rating}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    
                    IconButton(
                        onClick = onAddToCart,
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add to Order", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}


// ==================== 3. DIGITAL GARDEN PLANNER ====================
@Composable
fun PlannerScreen(viewModel: MainViewModel, placedPlants: List<GardenPlant>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = "Digital Garden Planner 2030", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        Text(
            text = "Plot seed locations below. Advance age to predict growth spreads and receive chemical warnings.",
            fontSize = 11.sp,
            color = Color.Gray
        )
        
        // Plant Placement Brush Selector Box (Lavender, maple, climbing rose)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(text = "Choose Seed Template:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    val selectionItems = listOf(
                        "plant_lavender" to "💜 Lavender",
                        "plant_japanesemaple" to "🍁 Red Maple",
                        "plant_englishrose" to "🌹 English Rose",
                        "plant_monsteradeliciosa" to "🌿 Monstera"
                    )
                    items(selectionItems) { (id, label) ->
                        val active = viewModel.selectedPlannerPlantId == id
                        FilterChip(
                            selected = active,
                            onClick = { viewModel.selectedPlannerPlantId = id },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
        
        // Parameters Controller panel (Soil, Sunlight, Growth age timeline slider)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Soil selection drop down preview
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = "Soil Acid/Density:", fontSize = 10.sp, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.plannerSoilType = when (viewModel.plannerSoilType) {
                            "Humus" -> "Clay Soil"
                            "Clay Soil" -> "Well-drained Sand"
                            else -> "Humus"
                        }
                    }) {
                        Text(text = viewModel.plannerSoilType, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Icon(Icons.Default.ArrowDropDown, "", Modifier.size(16.dp))
                    }
                }
            }
            
            // Sunlight analyzer toggle
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = "UV Solar Level:", fontSize = 10.sp, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.plannerSunlightMode = when (viewModel.plannerSunlightMode) {
                            "Normal" -> "Scorching UV"
                            "Scorching UV" -> "Sifted Shade"
                            else -> "Normal"
                        }
                    }) {
                        Text(text = viewModel.plannerSunlightMode, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Icon(Icons.Default.WbSunny, "", Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
        
        // Compatibility Chemical Alerts based on active placement & parameters
        val hasClayMatch = viewModel.plannerSoilType == "Clay Soil"
        val hasLavenderPlaced = placedPlants.any { it.plantId == "plant_lavender" }
        if (hasClayMatch && hasLavenderPlaced) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF0ED)),
                border = BorderStroke(1.dp, Color(0xFFE96A50))
            ) {
                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, "", tint = Color(0xFFE96A50), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Foliage incompatibility: English Lavender will decay in wet Clay soil. Well-drained Sand recommended!",
                        color = Color(0xFF7A2010),
                        fontSize = 10.sp
                    )
                }
            }
        }
        
        // timeline slider for estimating growth over 5 years
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Predictive Timeline: ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = if (viewModel.simulatedGrowthYears == 0) "Seeds (Just Planted)" else "+ ${viewModel.simulatedGrowthYears} Years Growth!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Slider(
                    value = viewModel.simulatedGrowthYears.toFloat(),
                    onValueChange = { viewModel.simulatedGrowthYears = it.toInt() },
                    valueRange = 0f..5f,
                    steps = 4,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                )
            }
        }
        
        // 6x6 Grid Plot Canvas (Interactive click to plant seeds)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFFE1DCD3), RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFFD2C7B7), RoundedCornerShape(12.dp))
        ) {
            // Grid draw representing plot
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0..5) {
                    Row(modifier = Modifier.weight(1f)) {
                        for (col in 0..5) {
                            val x = col.toFloat()
                            val y = row.toFloat()
                            val placedAtCell = placedPlants.find { (it.posX - x).absoluteValue < 0.1f && (it.posY - y).absoluteValue < 0.1f }
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .border(0.5.dp, Color(0xFFD2C7B7).copy(alpha = 0.5f))
                                    .clickable {
                                        if (placedAtCell != null) {
                                            viewModel.deleteGardenPlant(placedAtCell.id)
                                        } else {
                                            viewModel.placePlantInGarden(x, y)
                                        }
                                    }
                            ) {
                                if (placedAtCell != null) {
                                    // Scale size dynamically based on simulated years
                                    val sizeFactor = 16.dp + (viewModel.simulatedGrowthYears * 6).dp
                                    val bubbleColor = when (placedAtCell.plantId) {
                                        "plant_lavender" -> Color(0xFF9070A6)
                                        "plant_englishrose" -> Color(0xFFE25D6B)
                                        "plant_monsteradeliciosa" -> Color(0xFF4C8D62)
                                        else -> Color(0xFFE6A74C)
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(sizeFactor)
                                            .background(bubbleColor, CircleShape)
                                            .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                    ) {
                                        Text(
                                            text = placedAtCell.name.take(1),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            if (placedPlants.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.05f))
                ) {
                    Text(
                        text = "TAP CELLS TO PLANT SEEDS\n(Grid size scales as timeline slider is advanced)",
                        color = Color(0xFF5A5349),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "${placedPlants.size} Species Active", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(text = "Reset Layout", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { viewModel.clearGardenPlanner() })
        }
    }
}


// ==================== 4. PLANT ID & GENERAL AI WORKSPACE ====================
@Composable
fun IdAndAiScreen(viewModel: MainViewModel) {
    var subTab by remember { mutableStateOf("ID Scanner") } // "ID Scanner", "AI Assistant"
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Double Switch tab
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(selected = subTab == "ID Scanner", onClick = { subTab = "ID Scanner" }, shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)) {
                Text("📸 Diagnostic Scanner", fontSize = 12.sp)
            }
            SegmentedButton(selected = subTab == "AI Assistant", onClick = { subTab = "AI Assistant" }, shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)) {
                Text("💬 Care Cohort", fontSize = 12.sp)
            }
        }
        
        if (subTab == "ID Scanner") {
            // Viewfinder Camera simulation with uploaded sample plants list
            Text(text = "Horticultural AI Shutter Sensor", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.Black, RoundedCornerShape(12.dp))
                    .border(2.dp, Color.Gray, RoundedCornerShape(12.dp))
            ) {
                // If a sample is selected, show it as background
                if (viewModel.selectedSamplePhotoIndex >= 0) {
                    val p_img = when (viewModel.selectedSamplePhotoIndex) {
                        0 -> "https://images.unsplash.com/photo-1549646849-dfc9f1a2380f?q=80&w=400&auto=format&fit=crop"
                        1 -> "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?q=80&w=400&auto=format&fit=crop"
                        else -> "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=400&auto=format&fit=crop"
                    }
                    AsyncImage(
                        model = p_img,
                        contentDescription = "Viewfinder plant",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.PhotoCamera, "", tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("TAP A PHOTOGRAPH IN LIBRARY TRAY BELOW TO SYNC", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, textAlign = TextAlign.Center)
                    }
                }
                
                // Camera Control overlay (shutter line, flash indicator)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.cameraFlashActive = !viewModel.cameraFlashActive },
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (viewModel.cameraFlashActive) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            tint = if (viewModel.cameraFlashActive) Color.Yellow else Color.White,
                            contentDescription = "Flash",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            
            // Sample organic photo tray selection
            Text(text = "Choose Sample Image from Gallery:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val mockThumbnails = listOf(
                    "English Lavender" to "https://images.unsplash.com/photo-1549646849-dfc9f1a2380f?q=80&w=200&auto=format&fit=crop",
                    "Split Monstera" to "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?q=80&w=200&auto=format&fit=crop",
                    "English Climber" to "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=200&auto=format&fit=crop"
                )
                
                mockThumbnails.forEachIndexed { index, (label, url) ->
                    val isSelected = viewModel.selectedSamplePhotoIndex == index
                    Card(
                        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clickable { viewModel.selectedSamplePhotoIndex = index }
                    ) {
                        Box {
                            AsyncImage(model = url, contentDescription = "", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                            Text(text = label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomCenter).padding(2.dp))
                        }
                    }
                }
            }
            
            // Trigger Scan button
            Button(
                onClick = { 
                    // Feed a mock bitmap or dispatch analysis
                    val mockBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
                    viewModel.runPlantIdentification(mockBitmap)
                },
                enabled = viewModel.selectedSamplePhotoIndex >= 0 && !viewModel.isIDLoading,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("id_shutter_button")
            ) {
                if (viewModel.isIDLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                } else {
                    Text("Identify Selected Specimen", fontWeight = FontWeight.Bold)
                }
            }
            
            // parchment style card showing analysis results
            viewModel.plantIDResult?.let { result ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = LeafSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "RHS Diagnostic Report:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = result, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
            
        } else {
            // Conversational Gardening Assistant chat module
            Text(text = "AI-Powered Gardening Companion", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(viewModel.chatMessages) { (text, isUser) ->
                        val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                                ),
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                ),
                                modifier = Modifier
                                    .align(alignment)
                                    .widthIn(max = 260.dp)
                            ) {
                                Text(
                                    text = text,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
                
                if (viewModel.isAILoading) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.5f))) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                }
            }
            
            // Suggestion shortcuts
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val preloads = listOf("Pruning roses?", "Lawn soil tips?", "Is frost coming?")
                preloads.forEach { pill ->
                    AssistChip(
                        onClick = { 
                            viewModel.activeChatInput = pill
                        },
                        label = { Text(pill, fontSize = 10.sp) }
                    )
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.activeChatInput,
                    onValueChange = { viewModel.activeChatInput = it },
                    placeholder = { Text("Consult gardener companion...", fontSize = 12.sp) },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("ai_assistant_input")
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = { viewModel.sendAssistantMessage() },
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .testTag("ai_send_button")
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}


// ==================== 5. LOYALTY & CAFE INTEGRATION ====================
@Composable
fun LoyaltyAndCafeScreen(viewModel: MainViewModel, loyalty: LoyaltyProfile) {
    var section by remember { mutableStateOf("Wallet & Perks") } // "Wallet & Perks", "Plantside Bistro"
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Toggle tabs
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(selected = section == "Wallet & Perks", onClick = { section = "Wallet & Perks" }, shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)) {
                Text("🌟 Points & Challenges", fontSize = 12.sp)
            }
            SegmentedButton(selected = section == "Plantside Bistro", onClick = { section = "Plantside Bistro" }, shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)) {
                Text("☕ Coffee Ordering", fontSize = 12.sp)
            }
        }
        
        if (section == "Wallet & Perks") {
            // Glassmorphism digital membership card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("GREENROOTS FAMILY", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("Tom Shovel", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Filled.EnergySavingsLeaf, "", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(36.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("TIER CLASS STATE", color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp)
                            Text(
                                text = loyalty.tier, 
                                color = MaterialTheme.colorScheme.tertiary, 
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("LOYALTY BALANCE", color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp)
                            Text("${loyalty.points} PTS", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Simple barcode line representing customer scanner token
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(Color.White, RoundedCornerShape(4.dp))
                    ) {
                        Text(
                            text = "|| ||| |||| | | ||| | || |||| || ||",
                            color = Color.Black,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
            
            // Tier Perks Info
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Tier Milestones:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "• Green Member: Basic checkout credits. (0-249 PTS)", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "• Gold Gardener: 10% store-wide discount. (250-499 PTS)", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "• Platinum Grower: First access on rare monsteras & free café coffee coupon. (500+ PTS)", fontSize = 11.sp, color = Color.DarkGray)
                }
            }
            
            // Referral and challenge triggers
            Text(text = "Earn Loyalty Bonus Points:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.GroupAdd, "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Text("Recommend Friends", fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                        Text("+50 PTS Per Join", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.inviteReferral() },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("refer_friend_button")
                        ) {
                            Text("Invite", fontSize = 10.sp)
                        }
                    }
                }
                
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.SelfImprovement, "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Text("Compost Challenge", fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                        Text("+25 PTS Awarded", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        var completedChallenge by remember { mutableStateOf(false) }
                        Button(
                            onClick = { 
                                completedChallenge = true
                                viewModel.reserveWorkshop("Horticultural Challenge Integration", "Challenges Completed", "10:00", 0.0, 25)
                            },
                            enabled = !completedChallenge,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text(if (completedChallenge) "Claimed" else "Join", fontSize = 10.sp)
                        }
                    }
                }
            }
            
        } else {
            // Plantside Bistro & Café panel
            Text(text = "Plantside Botanical Bistro menu", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            
            // Reserved table indicator
            if (viewModel.reservedTableNum != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Coffee, "", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Confirmed Reservation: Table ${viewModel.reservedTableNum} reserved at ${viewModel.reservedTimeSlot}!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            val orderSuccess = viewModel.caféOrderSuccessMsg
            if (orderSuccess != null) {
                Card(colors = CardDefaults.cardColors(containerColor = LeafSecondary), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = orderSuccess, fontSize = 11.sp)
                        IconButton(onClick = { viewModel.caféOrderSuccessMsg = null }) {
                            Icon(Icons.Default.Close, "", Modifier.size(16.dp))
                        }
                    }
                }
            }
            
            // Cafe Items ordering grid list
            Box(modifier = Modifier.weight(1f)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StaticData.cafeItems) { cafe ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                Box(modifier = Modifier.fillMaxWidth().height(80.dp)) {
                                    AsyncImage(model = cafe.imageUrl, contentDescription = "", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                                Column(modifier = Modifier.padding(6.dp)) {
                                    Text(text = cafe.name, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(text = "£${"%.2f".format(cafe.price)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = { viewModel.orderCaféItem(cafe) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.fillMaxWidth().height(28.dp).testTag("cafe_buy_${cafe.id}")
                                    ) {
                                        Text("Buy & earn +${cafe.pointsReward} PTS", fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // table reservation Form
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = "Reserve Plantside Bistro table:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        var tableNum by remember { mutableStateOf("4") }
                        var timeVal by remember { mutableStateOf("14:30") }
                        
                        OutlinedTextField(
                            value = tableNum,
                            onValueChange = { tableNum = it },
                            placeholder = { Text("T#") },
                            modifier = Modifier.weight(1f).height(50.dp)
                        )
                        OutlinedTextField(
                            value = timeVal,
                            onValueChange = { timeVal = it },
                            placeholder = { Text("Time") },
                            modifier = Modifier.weight(2f).height(50.dp)
                        )
                        Button(
                            onClick = { viewModel.reserveCafeTable(tableNum.toIntOrNull() ?: 1, timeVal) },
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Book", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}


// ==================== 6. WORKSHOPS & RESERVATIONS SCREEN ====================
@Composable
fun BookingsScreen(viewModel: MainViewModel, bookedTickets: List<WorkshopBooking>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = "Events & Workshops Master Class", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        Text(text = "Acquire new gardening certifications. Loyalty points awarded immediately on booking.", fontSize = 11.sp, color = Color.Gray)
        
        // Active Tickets inventory lists
        if (bookedTickets.isNotEmpty()) {
            Text(text = "Your Confirmed Entry Passes:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(bookedTickets) { tix ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = tix.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = "📅 ${tix.dateStr} | ⏰ ${tix.slotTime}", fontSize = 10.sp, color = Color.DarkGray)
                            Text(text = "Cost: £${tix.price} | Attendee: ${tix.attendeeName}", fontSize = 10.sp)
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Cancel Pass (-${tix.pointsReward} PTS)",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { viewModel.cancelWorkshopBooking(tix.id, tix.pointsReward) }
                            )
                        }
                    }
                }
            }
            Divider(modifier = Modifier.padding(vertical = 4.dp))
        }
        
        // Workshop schedule list
        val workshops = listOf(
            Triple("Flower Meadow Arranging Class", "Spring Floral masterclass with Chelsea designers.", 25.00 to 45),
            Triple("Professional Terrarium Building", "Assemble smart biosensors in dynamic glassware.", 18.00 to 20),
            Triple("Japanese Acer Bonsai Workshop", "Bespoke branch contouring and root pruning guides.", 40.00 to 80),
            Triple("Sow Meadow Seeds for Kids", "Creative environmental discovery with mud pies.", 5.00 to 10)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(workshops) { (title, desc, pointsPricePair) ->
                val price = pointsPricePair.first
                val pts = pointsPricePair.second
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                Text(text = "+ $pts PTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Text(text = desc, fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Entry Fee: £${"%.2f".format(price)}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Button(
                                onClick = { viewModel.reserveWorkshop(title, "June 15th, 2026", "11:00 AM", price, pts) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp).testTag("book_${title.take(6)}")
                            ) {
                                Text("Reserve Seat", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==================== 7. STORE LOCATOR SCREEN ====================
@Composable
fun LocatorScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = "Garden Centre Store Locator", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        Text(text = "Check regional garden store stock limits and facility availability.", fontSize = 11.sp, color = Color.Gray)
        
        // Simulated map view banner block
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(Color(0xFFCCDCC0), RoundedCornerShape(12.dp))
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw a simple path mimicking water bodies & store circles
                drawCircle(color = Color(0xFF6C8C56), radius = 40f, center = Offset(200f, 150f))
                drawCircle(color = Color(0xFF1E4E2D), radius = 15f, center = Offset(200f, 150f)) // London Store dot
                drawCircle(color = Color(0xFF1E4E2D), radius = 15f, center = Offset(500f, 90f))  // Bath Store dot
            }
            Text(
                text = "📍 MAP SATELLITE ACTIVE",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                    .padding(4.dp)
            )
        }
        
        // Store locations selection tray
        Text(text = "Select Branch Garden Hub:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(StaticData.stores) { store ->
                val active = viewModel.selectedStore.id == store.id
                Card(
                    border = if (active) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.selectBranchStore(store.id) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = store.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = store.distance, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = "📍 ${store.address}", fontSize = 11.sp, color = Color.Gray)
                        Text(text = "📞 ${store.phone}", fontSize = 10.sp, color = Color.Gray)
                        
                        // Facilities layout row (Aquatics, PetDept, Cafe)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (store.hasCafe) ImageBadge(label = "Café", icon = Icons.Default.Coffee)
                            if (store.hasAquatics) ImageBadge(label = "Aquatics", icon = Icons.Default.Water)
                            if (store.hasFurniture) ImageBadge(label = "Showroom", icon = Icons.Default.Weekend)
                            if (store.hasPetDept) ImageBadge(label = "Pet Care", icon = Icons.Default.Pets)
                            if (store.hasTradeHub) ImageBadge(label = "Trade Hub", icon = Icons.Default.BusinessCenter)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImageBadge(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .background(Color(0xFFE8ECE5), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = "", tint = Color(0xFF335022), modifier = Modifier.size(10.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = label, fontSize = 8.5.sp, color = Color(0xFF335022), fontWeight = FontWeight.Bold)
        }
    }
}


// ==================== 8. TRADE & BUSINESS DASHBOARD ====================
@Composable
fun DashboardTradeScreen(viewModel: MainViewModel) {
    var tradeTab by remember { mutableStateOf("Contractor Trade") } // "Contractor Trade", "Manager Control"
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(selected = tradeTab == "Contractor Trade", onClick = { tradeTab = "Contractor Trade" }, shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)) {
                Text("🚜 Landscaper Trade", fontSize = 12.sp)
            }
            SegmentedButton(selected = tradeTab == "Manager Control", onClick = { tradeTab = "Manager Control" }, shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)) {
                Text("📊 Manager Analytics", fontSize = 12.sp)
            }
        }
        
        if (tradeTab == "Contractor Trade") {
            Text(text = "Contractor & Designer Trade Accounts", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(text = "Register with your trading license to unlock wholesale 20% trade pricing on bulk perennial orders.", fontSize = 11.sp, color = Color.Gray)
            
            if (viewModel.isTradeVerified) {
                Card(colors = CardDefaults.cardColors(containerColor = LeafSecondary), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "✅ Trade Verification Approved!", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Company: ${viewModel.tradeCompanyName}", fontSize = 11.sp)
                        Text(text = "Trade ID: ${viewModel.tradeLicenseId}", fontSize = 11.sp)
                        Text(text = "Catalog adjustment unlocked: Wholesale 20% automatic discount applied across checkout flows.", fontSize = 10.sp, color = Color.DarkGray, fontStyle = FontStyle.Italic)
                    }
                }
            } else {
                var compInput by remember { mutableStateOf("Chelsea Garden Design Co.") }
                var tradeId by remember { mutableStateOf("TRADE-8772-LHR") }
                
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Submit Trade Credentials:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        OutlinedTextField(
                            value = compInput,
                            onValueChange = { compInput = it },
                            label = { Text("Company Name", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tradeId,
                            onValueChange = { tradeId = it },
                            label = { Text("Horticultural License Number / VAT ID", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { viewModel.submitTradeVerification(compInput, tradeId) },
                            modifier = Modifier.align(Alignment.End).testTag("verify_trade_button")
                        ) {
                            Text("Verify License", fontSize = 11.sp)
                        }
                    }
                }
            }
            
            // Trade perks catalog listing
            Text(text = "Specimen Bulk trade rates (50+ bulk):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = "• Crimson Maple Bonsai: £22.00 (RRP £45.00)", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "• English Lavender: £4.50 (RRP £8.99)", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "• Organic Fleece Wrap: £7.20 (RRP £9.99)", fontSize = 11.sp, color = Color.DarkGray)
                }
            }
            
        } else {
            // Store Manager Control Room & Analytics Dashboard
            Text(text = "Garden Store Management Dashboard", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            
            // Stats grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Gross Sales", fontSize = 10.sp, color = Color.Gray)
                        Text("£24,850", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                Card(modifier = Modifier.weight(1f).background(MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Active Passes", fontSize = 10.sp, color = Color.Gray)
                        Text("114 Booked", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
            
            // Price adjuster multiplier slider
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Store-wide Price Multiplier:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "x ${"%.2f".format(viewModel.dashboardMockPriceMultiplier)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Slider(
                        value = viewModel.dashboardMockPriceMultiplier,
                        onValueChange = { viewModel.dashboardMockPriceMultiplier = it },
                        valueRange = 0.5f..2.0f
                    )
                }
            }
            
            // Restock controls
            Text(text = "Trigger Warehouse Actions:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = { 
                    viewModel.managerRestockToast = "Dispatched restock orders for Chelsea Lavender greenhouse lines!"
                },
                modifier = Modifier.fillMaxWidth().testTag("manager_restock_button")
            ) {
                Icon(Icons.Default.CloudSync, "")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Run Lavender Greenhouse restock", fontSize = 11.sp)
            }
            
            viewModel.managerRestockToast?.let { toast ->
                Card(colors = CardDefaults.cardColors(containerColor = LeafSecondary), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = toast, fontSize = 10.sp)
                        IconButton(onClick = { viewModel.managerRestockToast = null }, modifier = Modifier.size(16.dp)) {
                            Icon(Icons.Default.Close, "")
                        }
                    }
                }
            }
        }
    }
}
