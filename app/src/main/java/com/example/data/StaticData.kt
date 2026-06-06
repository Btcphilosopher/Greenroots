package com.example.data

data class PlantItem(
    val id: String,
    val name: String,
    val botanicalName: String,
    val description: String,
    val price: Double,
    val stockLevel: Int,
    val sunlight: String, // Full Sun, Moderate, Shade
    val soil: String, // Well-drained, Acidic, Clay, Humus-rich
    val floweringPeriod: String, // Spring-Summer, Summer-Autumn, Autumn-Winter
    val hardiness: String, // Hardy (H4+), Half-Hardy, Tender (H2)
    val matureSize: String, // e.g., 1.5m x 1m
    val imageUrl: String,
    val category: String = "Plants"
)

data class ProductItem(
    val id: String,
    val name: String,
    val category: String, // Tools, Compost, Furniture, Seasonal, BBQ
    val description: String,
    val price: Double,
    val stockLevel: Int,
    val rating: Float,
    val imageUrl: String
)

data class StoreLocation(
    val id: String,
    val name: String,
    val address: String,
    val distance: String,
    val hours: String,
    val phone: String,
    val hasCafe: Boolean = true,
    val hasAquatics: Boolean = false,
    val hasFurniture: Boolean = false,
    val hasPetDept: Boolean = false,
    val hasTradeHub: Boolean = false
)

data class CafeItem(
    val id: String,
    val name: String,
    val category: String, // Drink, Main, Sweet
    val description: String,
    val price: Double,
    val pointsReward: Int,
    val imageUrl: String
)

data class SeasonalTask(
    val id: String,
    val title: String,
    val category: String, // Pruning, Protection, Planting, Feeding
    val description: String,
    val season: String, // Spring, Summer, Autumn, Winter
    val difficulty: String // Easy, Medium, Advanced
)

object StaticData {
    val plants = listOf(
        PlantItem(
            id = "plant_lavender",
            name = "English Lavender",
            botanicalName = "Lavandula angustifolia 'Munstead'",
            description = "A versatile, beautiful dwarf shrub famous for its aromatic purple flowers, attracting endless honeybees. Tolerates drought and hot gravelly layouts perfectly.",
            price = 8.99,
            stockLevel = 142,
            sunlight = "Full Sun",
            soil = "Well-drained / Alkaline",
            floweringPeriod = "Mid-Summer",
            hardiness = "Fully Hardy (H5)",
            matureSize = "0.6m x 0.6m",
            imageUrl = "https://images.unsplash.com/photo-1549646849-dfc9f1a2380f?q=80&w=600&auto=format&fit=crop"
        ),
        PlantItem(
            id = "plant_japanesemaple",
            name = "Crimson Japanese Maple",
            botanicalName = "Acer palmatum 'Atropurpureum'",
            description = "A stunning deciduous small specimen tree with lobed leaves turning bright fiery scarlet in autumn. Adds premium organic contouring to any courtyard or pond edge.",
            price = 45.00,
            stockLevel = 28,
            sunlight = "Partial Shade",
            soil = "Moist, Sandy / Acidic",
            floweringPeriod = "Non-flowering (Foliage)",
            hardiness = "Hardy (H4)",
            matureSize = "4.0m x 4.0m",
            imageUrl = "https://images.unsplash.com/photo-1502082553048-f009c37129b9?q=80&w=600&auto=format&fit=crop"
        ),
        PlantItem(
            id = "plant_snake",
            name = "Mother-in-Law's Tongue",
            botanicalName = "Sansevieria trifasciata 'Laurentii'",
            description = "An architectural darling. Tough, upright variegated yellow-margined leaves. Excellent at filtering indoor air and highly forgiving of neglect and dry winter climates.",
            price = 18.50,
            stockLevel = 95,
            sunlight = "Low to Bright Indirect",
            soil = "Fast-Draining Cacti Mix",
            floweringPeriod = "Rarely (Winter)",
            hardiness = "Tender (H1c)",
            matureSize = "1.0m x 0.3m",
            imageUrl = "https://images.unsplash.com/photo-1596547609652-9cf5d8d76921?q=80&w=600&auto=format&fit=crop"
        ),
        PlantItem(
            id = "plant_englishrose",
            name = "Climbing David Austin Rose",
            botanicalName = "Rosa 'Gertrude Jekyll'",
            description = "The quintessential rose with highly fragrant, large glowing pink double blooms. Climbs trellises and brick arches elegantly. Reliable and highly disease resistant.",
            price = 24.99,
            stockLevel = 55,
            sunlight = "Full Sun",
            soil = "Rich / Clay / Moist",
            floweringPeriod = "Late Spring - Summer",
            hardiness = "Very Hardy (H6)",
            matureSize = "3.0m x 1.2m",
            imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=600&auto=format&fit=crop"
        ),
        PlantItem(
            id = "plant_monsteradeliciosa",
            name = "Split-Leaf Philodendron",
            botanicalName = "Monstera deliciosa",
            description = "A classic tropical indoor plant known for its dramatic leaf fenestrations. Perfect for large corners in modern living rooms. Easy care with structural moss poles.",
            price = 22.00,
            stockLevel = 84,
            sunlight = "Indirect Light",
            soil = "Peat-Rich / Moist",
            floweringPeriod = "Non-flowering (Indoor)",
            hardiness = "Tender (H1b)",
            matureSize = "2.5m x 1.5m",
            imageUrl = "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?q=80&w=600&auto=format&fit=crop"
        ),
        PlantItem(
            id = "plant_rare_variegated_monstera",
            name = "Albo Variegated Monstera (Rare)",
            botanicalName = "Monstera deliciosa 'Albo Borsigiana'",
            description = "Highly coveted collector's plant showing striking snow-white variegation blocks. Limited premium stock, reserved for Platinum Grower reward members.",
            price = 145.00,
            stockLevel = 5,
            sunlight = "Bright Indirect",
            soil = "Chunky Aroid Mix",
            floweringPeriod = "Non-flowering",
            hardiness = "Tender (H1a)",
            matureSize = "1.8m x 1.0m",
            imageUrl = "https://images.unsplash.com/photo-1545167622-3a6ac756afa4?q=80&w=600&auto=format&fit=crop"
        )
    )

    val products = listOf(
        ProductItem(
            id = "prod_bbq",
            name = "Napoleon Prestige PRO Smart BBQ",
            category = "Outdoor Living",
            description = "Redefining outdoor hospitality for 2030. Electronic ignition, integrated safety glow knobs, infrared sizzle zone burner, and dual-zone automatic temperature syncing.",
            price = 1299.00,
            stockLevel = 12,
            rating = 4.9f,
            imageUrl = "https://images.unsplash.com/photo-1555507036-ab1f4038808a?q=80&w=600&auto=format&fit=crop"
        ),
        ProductItem(
            id = "prod_compost",
            name = "Premium Organic Multi-Purpose Compost",
            category = "Garden Supplies",
            description = "Peat-free, completely organic compost enhanced with natural biochar and active root-boosting mycorrhizal fungi. Retains moisture for up to 4 weeks.",
            price = 9.99,
            stockLevel = 500,
            rating = 4.7f,
            imageUrl = "https://images.unsplash.com/photo-1616514197671-15d99ce7a6f8?q=80&w=600&auto=format&fit=crop"
        ),
        ProductItem(
            id = "prod_furniture",
            name = "Svalbard Modular Teak Garden Sofa",
            category = "Outdoor Living",
            description = "A luxurious 5-piece modular lounge set crafted from durable Grade-A sustainable teak. High-performance, water-resistant quick-dry cushions in sand-beige.",
            price = 850.00,
            stockLevel = 8,
            rating = 4.8f,
            imageUrl = "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?q=80&w=600&auto=format&fit=crop"
        ),
        ProductItem(
            id = "prod_pruners",
            name = "Felco Elite Ergonomic Shears",
            category = "Garden Supplies",
            description = "Professional-grade garden shears featuring hardened steel blades, cushioned handle ergonomics, and an integrated wire-cutting notch. Lifetime engineering guarantee.",
            price = 59.99,
            stockLevel = 135,
            rating = 4.9f,
            imageUrl = "https://images.unsplash.com/photo-1416879595882-3373a0480b5b?q=80&w=600&auto=format&fit=crop"
        ),
        ProductItem(
            id = "prod_smart_sensor",
            name = "Greenroots Smart Soil Wifi Probe",
            category = "Garden Supplies",
            description = "Checks nitrogen, phosphorus, potassium, ambient moisture, and soil temperature. Synchronizes in real-time with the Greenroots Gardening Assistant app.",
            price = 39.99,
            stockLevel = 120,
            rating = 4.6f,
            imageUrl = "https://images.unsplash.com/photo-1516253593875-bd7ba052fbc5?q=80&w=600&auto=format&fit=crop"
        )
    )

    val stores = listOf(
        StoreLocation(
            id = "store_london_west",
            name = "Greenroots Royal Chelsea",
            address = "Battersea Park Rd, London SW11 4NJ",
            distance = "1.8 mi",
            hours = "08:30 - 20:00 (Sun: 10:00 - 17:00)",
            phone = "+44 207 455 9011",
            hasCafe = true,
            hasAquatics = true,
            hasFurniture = true,
            hasPetDept = true,
            hasTradeHub = true
        ),
        StoreLocation(
            id = "store_bath",
            name = "Greenroots Bath Riverside",
            address = "Warmley Rd, Bath BA1 3NJ",
            distance = "8.2 mi",
            hours = "09:00 - 18:00 (Sun: 10:30 - 16:30)",
            phone = "+44 1225 788 123",
            hasCafe = true,
            hasAquatics = false,
            hasFurniture = true,
            hasPetDept = false,
            hasTradeHub = false
        ),
        StoreLocation(
            id = "store_edinburgh",
            name = "Greenroots Edinburgh North",
            address = "Inverleith Place, Edinburgh EH3 5QH",
            distance = "14.5 mi",
            hours = "09:00 - 19:30 (Sun: 11:00 - 17:00)",
            phone = "+44 131 343 0019",
            hasCafe = true,
            hasAquatics = true,
            hasFurniture = false,
            hasPetDept = true,
            hasTradeHub = true
        )
    )

    val cafeItems = listOf(
        CafeItem(
            id = "cafe_herbal",
            name = "Horticultural Infusion Tea",
            category = "Drink",
            description = "Organic lemon verbena, fresh chamomile flower buds, and sweet mint hand-harvested directly from our display greenhouses.",
            price = 3.80,
            pointsReward = 15,
            imageUrl = "https://images.unsplash.com/photo-1576092768241-dec231879fc3?q=80&w=300&auto=format&fit=crop"
        ),
        CafeItem(
            id = "cafe_burger",
            name = "Rosemary Sourdough Burger",
            category = "Main",
            description = "Plant-based premium garden patty, melted mature cheddar, wild rocket leaves, and a tangy homemade sundried tomato relic relish.",
            price = 12.90,
            pointsReward = 35,
            imageUrl = "https://images.unsplash.com/photo-1508737027454-e6454ef45afd?q=80&w=300&auto=format&fit=crop"
        ),
        CafeItem(
            id = "cafe_scone",
            name = "Warm Elderflower & Berry Scon",
            category = "Sweet",
            description = "Freshly baked in-store scone accented with botanical elderflower petals, served alongside thick Dorset clotted cream and strawberry forest jam.",
            price = 5.20,
            pointsReward = 20,
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?q=80&w=300&auto=format&fit=crop"
        )
    )

    val seasonalTasks = listOf(
        SeasonalTask("t1", "Prune Climbing Roses", "Pruning", "Using Felco garden shears, cut clean away dead or decaying stems just above an outward-facing bud.", "Spring", "Medium"),
        SeasonalTask("t2", "Sow Summer Meadows", "Planting", "Sow a rich mix of cornflowers, wild poppies, and buttercups for gorgeous biodiverse meadow beds.", "Spring", "Easy"),
        SeasonalTask("t3", "Automated Irrigation Sync", "Feeding", "Pair your smart greenhouse node or soil sensor with our app to prevent root scorch.", "Summer", "Advanced"),
        SeasonalTask("t4", "Cover Warm Tender Plants", "Protection", "Use organic horticultural fleece to insulate tree ferns and exotic monsteras before the first autumn ground frost.", "Autumn", "Medium"),
        SeasonalTask("t5", "Plant Spring Allium Bulbs", "Planting", "Bury flowering bulbs 10cm deep in well-aerained humus soil, ready for a spectacular May bloom.", "Autumn", "Easy"),
        SeasonalTask("t6", "Greenhouse Climate Tuning", "Protection", "Ensure greenhouse heaters don't drop below 7°C to insulate dormant tender species.", "Winter", "Advanced")
    )
}
