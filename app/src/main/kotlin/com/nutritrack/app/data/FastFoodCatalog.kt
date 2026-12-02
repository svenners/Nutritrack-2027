package com.nutritrack.app.data

/**
 * Official nutritional dataset for major fast food chains:
 * - McDonald's (UK, Portugal, Brazil)
 * - Burger King (UK, Portugal, Brazil)
 * - KFC (UK, Portugal, Brazil)
 *
 * Sourced directly from official regional restaurant nutrition disclosure guides
 * (McDonald's UK/PT/BR, Burger King UK/PT/BR, and KFC UK/PT/BR).
 */
object FastFoodCatalog {

    val items: List<FoodItem> = listOf(
        // ====================================================================
        // MCDONALD'S - UNITED KINGDOM (UK)
        // ====================================================================
        FoodItem(
            id = "ff_mcd_uk_big_mac",
            name = "Big Mac",
            brandOrSource = "McDonald's (UK)",
            barcode = null,
            servingDescription = "1 burger (219g)",
            servingWeightGrams = 219.0,
            calories = 493,
            proteinGrams = 26.0,
            carbsGrams = 42.0,
            fatGrams = 24.0,
            micros = Micronutrients(
                fiberGrams = 3.8,
                sodiumMg = 880.0,
                calciumMg = 180.0,
                ironMg = 4.2
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_uk_quarter_pounder_cheese",
            name = "Quarter Pounder with Cheese",
            brandOrSource = "McDonald's (UK)",
            barcode = null,
            servingDescription = "1 burger (198g)",
            servingWeightGrams = 198.0,
            calories = 507,
            proteinGrams = 31.0,
            carbsGrams = 38.0,
            fatGrams = 26.0,
            micros = Micronutrients(
                fiberGrams = 2.7,
                sodiumMg = 920.0,
                calciumMg = 210.0,
                ironMg = 4.8
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_uk_mcplant",
            name = "McPlant (Plant-Based)",
            brandOrSource = "McDonald's (UK)",
            barcode = null,
            servingDescription = "1 burger (209g)",
            servingWeightGrams = 209.0,
            calories = 429,
            proteinGrams = 19.0,
            carbsGrams = 46.0,
            fatGrams = 20.0,
            micros = Micronutrients(
                fiberGrams = 4.4,
                sodiumMg = 840.0,
                calciumMg = 140.0,
                ironMg = 3.6
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1520072959219-c595dc870360?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_uk_double_cheeseburger",
            name = "Double Cheeseburger",
            brandOrSource = "McDonald's (UK)",
            barcode = null,
            servingDescription = "1 burger (168g)",
            servingWeightGrams = 168.0,
            calories = 438,
            proteinGrams = 26.0,
            carbsGrams = 33.0,
            fatGrams = 23.0,
            micros = Micronutrients(
                fiberGrams = 2.3,
                sodiumMg = 840.0,
                calciumMg = 220.0,
                ironMg = 3.9
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_uk_mcnuggets_6pc",
            name = "Chicken McNuggets (6 pieces)",
            brandOrSource = "McDonald's (UK)",
            barcode = null,
            servingDescription = "6 pieces (106g)",
            servingWeightGrams = 106.0,
            calories = 261,
            proteinGrams = 16.0,
            carbsGrams = 16.0,
            fatGrams = 15.0,
            micros = Micronutrients(
                fiberGrams = 1.1,
                sodiumMg = 340.0,
                ironMg = 0.8
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_uk_fries_medium",
            name = "French Fries (Medium)",
            brandOrSource = "McDonald's (UK)",
            barcode = null,
            servingDescription = "1 portion (114g)",
            servingWeightGrams = 114.0,
            calories = 337,
            proteinGrams = 3.3,
            carbsGrams = 42.0,
            fatGrams = 17.0,
            micros = Micronutrients(
                fiberGrams = 3.8,
                sodiumMg = 240.0,
                potassiumMg = 580.0
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1576107232684-1279f3908594?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_uk_filet_o_fish",
            name = "Filet-O-Fish",
            brandOrSource = "McDonald's (UK)",
            barcode = null,
            servingDescription = "1 burger (135g)",
            servingWeightGrams = 135.0,
            calories = 319,
            proteinGrams = 14.0,
            carbsGrams = 37.0,
            fatGrams = 13.0,
            micros = Micronutrients(
                fiberGrams = 1.4,
                sodiumMg = 480.0,
                calciumMg = 110.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1525059696034-4967a8e1dca2?w=300&q=80"
        ),

        // ====================================================================
        // MCDONALD'S - PORTUGAL (PT)
        // ====================================================================
        FoodItem(
            id = "ff_mcd_pt_double_cheeseburger",
            name = "Double Cheeseburger",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (168g)",
            servingWeightGrams = 168.0,
            calories = 445,
            proteinGrams = 26.0,
            carbsGrams = 33.0,
            fatGrams = 23.0,
            micros = Micronutrients(
                fiberGrams = 2.3,
                sodiumMg = 960.0,
                potassiumMg = 390.0,
                calciumMg = 190.0,
                ironMg = 3.8
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_cheeseburger",
            name = "Cheeseburger",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (118g)",
            servingWeightGrams = 118.0,
            calories = 302,
            proteinGrams = 16.0,
            carbsGrams = 31.0,
            fatGrams = 12.0,
            micros = Micronutrients(
                fiberGrams = 1.8,
                sodiumMg = 640.0,
                potassiumMg = 240.0,
                calciumMg = 120.0,
                ironMg = 2.4
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_hamburger",
            name = "Hambúrguer",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (100g)",
            servingWeightGrams = 100.0,
            calories = 253,
            proteinGrams = 13.0,
            carbsGrams = 30.0,
            fatGrams = 8.8,
            micros = Micronutrients(
                fiberGrams = 1.7,
                sodiumMg = 480.0,
                potassiumMg = 220.0,
                calciumMg = 35.0,
                ironMg = 2.2
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_mcchicken",
            name = "McChicken",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (143g)",
            servingWeightGrams = 143.0,
            calories = 443,
            proteinGrams = 20.0,
            carbsGrams = 44.0,
            fatGrams = 20.0,
            micros = Micronutrients(
                fiberGrams = 2.5,
                sodiumMg = 720.0,
                potassiumMg = 280.0,
                calciumMg = 40.0,
                ironMg = 1.8
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_mcroyal_cheese",
            name = "McRoyal Cheese",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (204g)",
            servingWeightGrams = 204.0,
            calories = 523,
            proteinGrams = 31.0,
            carbsGrams = 38.0,
            fatGrams = 27.0,
            micros = Micronutrients(
                fiberGrams = 2.8,
                sodiumMg = 1000.0,
                potassiumMg = 410.0,
                calciumMg = 210.0,
                ironMg = 4.4
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_filet_o_fish",
            name = "Filet-o-Fish",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (138g)",
            servingWeightGrams = 138.0,
            calories = 331,
            proteinGrams = 15.0,
            carbsGrams = 37.0,
            fatGrams = 13.0,
            micros = Micronutrients(
                fiberGrams = 1.6,
                sodiumMg = 560.0,
                potassiumMg = 260.0,
                calciumMg = 75.0,
                ironMg = 1.2
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_batatas_medias",
            name = "Batatas Fritas (Médias)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 porção (114g)",
            servingWeightGrams = 114.0,
            calories = 330,
            proteinGrams = 4.0,
            carbsGrams = 41.0,
            fatGrams = 16.0,
            micros = Micronutrients(
                fiberGrams = 3.8,
                sodiumMg = 220.0,
                potassiumMg = 570.0
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1576107232684-1279f3908594?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_batatas_grandes",
            name = "Batatas Fritas (Grandes)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 porção (160g)",
            servingWeightGrams = 160.0,
            calories = 465,
            proteinGrams = 5.6,
            carbsGrams = 58.0,
            fatGrams = 23.0,
            micros = Micronutrients(
                fiberGrams = 5.3,
                sodiumMg = 310.0,
                potassiumMg = 800.0
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1576107232684-1279f3908594?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_mcnuggets_6pc",
            name = "Chicken McNuggets (6 unidades)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "6 unidades (106g)",
            servingWeightGrams = 106.0,
            calories = 261,
            proteinGrams = 16.0,
            carbsGrams = 16.0,
            fatGrams = 15.0,
            micros = Micronutrients(
                fiberGrams = 1.1,
                sodiumMg = 340.0,
                calciumMg = 12.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_mcnuggets_4pc",
            name = "Chicken McNuggets (4 unidades - Happy Meal)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "4 unidades (71g)",
            servingWeightGrams = 71.0,
            calories = 174,
            proteinGrams = 11.0,
            carbsGrams = 11.0,
            fatGrams = 9.8,
            micros = Micronutrients(
                fiberGrams = 0.7,
                sodiumMg = 230.0,
                calciumMg = 8.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_mcflurry_oreo",
            name = "McFlurry Oreo",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 copo (170g)",
            servingWeightGrams = 170.0,
            calories = 330,
            proteinGrams = 6.4,
            carbsGrams = 49.0,
            fatGrams = 12.0,
            micros = Micronutrients(
                fiberGrams = 1.0,
                sodiumMg = 210.0,
                calciumMg = 190.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_sundae_chocolate",
            name = "Sundae Chocolate",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 copo (150g)",
            servingWeightGrams = 150.0,
            calories = 275,
            proteinGrams = 5.8,
            carbsGrams = 44.0,
            fatGrams = 8.1,
            micros = Micronutrients(
                sodiumMg = 150.0,
                calciumMg = 180.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_maca_fatiada",
            name = "Maçã Fatiada (Happy Meal)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 saqueta (80g)",
            servingWeightGrams = 80.0,
            calories = 42,
            proteinGrams = 0.3,
            carbsGrams = 9.6,
            fatGrams = 0.2,
            micros = Micronutrients(
                fiberGrams = 1.9,
                sodiumMg = 4.0,
                potassiumMg = 95.0,
                vitaminCMg = 4.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_molho_barbecue",
            name = "Molho Barbecue (Dip)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 embalagem (25g)",
            servingWeightGrams = 25.0,
            calories = 43,
            proteinGrams = 0.3,
            carbsGrams = 10.0,
            fatGrams = 0.1,
            micros = Micronutrients(
                sodiumMg = 180.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔"
        ),
        FoodItem(
            id = "ff_mcd_pt_molho_agridoce",
            name = "Molho Agridoce (Dip)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 embalagem (25g)",
            servingWeightGrams = 25.0,
            calories = 49,
            proteinGrams = 0.2,
            carbsGrams = 12.0,
            fatGrams = 0.1,
            micros = Micronutrients(
                sodiumMg = 95.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔"
        ),
        FoodItem(
            id = "ff_mcd_pt_big_mac",
            name = "Big Mac",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (215g)",
            servingWeightGrams = 215.0,
            calories = 503,
            proteinGrams = 26.0,
            carbsGrams = 42.0,
            fatGrams = 25.0,
            micros = Micronutrients(
                fiberGrams = 3.1,
                sodiumMg = 880.0,
                calciumMg = 180.0,
                ironMg = 4.1
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_cbo",
            name = "CBO (Chicken Bacon Onion)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (235g)",
            servingWeightGrams = 235.0,
            calories = 619,
            proteinGrams = 26.0,
            carbsGrams = 59.0,
            fatGrams = 31.0,
            micros = Micronutrients(
                fiberGrams = 3.5,
                sodiumMg = 1120.0,
                calciumMg = 160.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_mcroyal_deluxe",
            name = "McRoyal Deluxe",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (225g)",
            servingWeightGrams = 225.0,
            calories = 530,
            proteinGrams = 30.0,
            carbsGrams = 39.0,
            fatGrams = 28.0,
            micros = Micronutrients(
                fiberGrams = 3.2,
                sodiumMg = 920.0,
                calciumMg = 190.0,
                ironMg = 4.3
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_sopa_lavrador",
            name = "Sopa à Lavrador / Sopa de Legumes",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 sopa (250g)",
            servingWeightGrams = 250.0,
            calories = 110,
            proteinGrams = 4.2,
            carbsGrams = 16.0,
            fatGrams = 3.1,
            micros = Micronutrients(
                fiberGrams = 3.8,
                sodiumMg = 680.0,
                potassiumMg = 310.0,
                vitaminCMg = 8.5
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_pastel_de_nata",
            name = "Pastel de Nata McCafé",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "1 pastel (65g)",
            servingWeightGrams = 65.0,
            calories = 156,
            proteinGrams = 2.8,
            carbsGrams = 21.0,
            fatGrams = 6.8,
            micros = Micronutrients(
                sodiumMg = 110.0,
                calciumMg = 45.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_pt_mcnuggets_9pc",
            name = "Chicken McNuggets (9 unidades)",
            brandOrSource = "McDonald's (Portugal)",
            barcode = null,
            servingDescription = "9 unidades (159g)",
            servingWeightGrams = 159.0,
            calories = 392,
            proteinGrams = 24.0,
            carbsGrams = 24.0,
            fatGrams = 22.0,
            micros = Micronutrients(
                fiberGrams = 1.6,
                sodiumMg = 510.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        ),

        // ====================================================================
        // MCDONALD'S - BRAZIL (BR) / MÉQUI
        // ====================================================================
        FoodItem(
            id = "ff_mcd_br_big_mac",
            name = "Big Mac",
            brandOrSource = "McDonald's / Méqui (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (215g)",
            servingWeightGrams = 215.0,
            calories = 503,
            proteinGrams = 27.0,
            carbsGrams = 45.0,
            fatGrams = 25.0,
            micros = Micronutrients(
                fiberGrams = 3.0,
                sodiumMg = 980.0,
                calciumMg = 180.0,
                ironMg = 4.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_br_cheddar_mcmelt",
            name = "Duplo Cheddar McMelt",
            brandOrSource = "McDonald's / Méqui (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (220g)",
            servingWeightGrams = 220.0,
            calories = 686,
            proteinGrams = 39.0,
            carbsGrams = 35.0,
            fatGrams = 43.0,
            micros = Micronutrients(
                fiberGrams = 2.2,
                sodiumMg = 1380.0,
                calciumMg = 280.0,
                ironMg = 4.5
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_br_quarteirao_queijo",
            name = "Quarteirão com Queijo",
            brandOrSource = "McDonald's / Méqui (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (202g)",
            servingWeightGrams = 202.0,
            calories = 523,
            proteinGrams = 30.0,
            carbsGrams = 37.0,
            fatGrams = 28.0,
            micros = Micronutrients(
                fiberGrams = 2.1,
                sodiumMg = 1050.0,
                calciumMg = 210.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_br_mcchicken",
            name = "McChicken",
            brandOrSource = "McDonald's / Méqui (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (143g)",
            servingWeightGrams = 143.0,
            calories = 395,
            proteinGrams = 15.0,
            carbsGrams = 39.0,
            fatGrams = 19.0,
            micros = Micronutrients(
                fiberGrams = 2.3,
                sodiumMg = 720.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_br_pao_de_queijo",
            name = "Pão de Queijo McCafé",
            brandOrSource = "McDonald's / Méqui (Brasil)",
            barcode = null,
            servingDescription = "1 unidade (60g)",
            servingWeightGrams = 60.0,
            calories = 198,
            proteinGrams = 4.2,
            carbsGrams = 24.0,
            fatGrams = 9.4,
            micros = Micronutrients(
                fiberGrams = 1.2,
                sodiumMg = 340.0,
                calciumMg = 95.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1618889482923-38250401a84e?w=300&q=80"
        ),
        FoodItem(
            id = "ff_mcd_br_torta_banana",
            name = "Torta de Banana Quentinha",
            brandOrSource = "McDonald's / Méqui (Brasil)",
            barcode = null,
            servingDescription = "1 torta (80g)",
            servingWeightGrams = 80.0,
            calories = 222,
            proteinGrams = 2.1,
            carbsGrams = 32.0,
            fatGrams = 9.7,
            micros = Micronutrients(
                fiberGrams = 2.0,
                sodiumMg = 140.0,
                potassiumMg = 180.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1535920527002-b35e96722eb9?w=300&q=80"
        ),

        // ====================================================================
        // BURGER KING - UNITED KINGDOM (UK)
        // ====================================================================
        FoodItem(
            id = "ff_bk_uk_whopper",
            name = "Whopper",
            brandOrSource = "Burger King (UK)",
            barcode = null,
            servingDescription = "1 burger (277g)",
            servingWeightGrams = 277.0,
            calories = 642,
            proteinGrams = 28.0,
            carbsGrams = 51.0,
            fatGrams = 36.0,
            micros = Micronutrients(
                fiberGrams = 3.5,
                sodiumMg = 940.0,
                calciumMg = 120.0,
                ironMg = 4.6
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_uk_double_whopper_cheese",
            name = "Double Whopper with Cheese",
            brandOrSource = "Burger King (UK)",
            barcode = null,
            servingDescription = "1 burger (374g)",
            servingWeightGrams = 374.0,
            calories = 952,
            proteinGrams = 54.0,
            carbsGrams = 53.0,
            fatGrams = 61.0,
            micros = Micronutrients(
                fiberGrams = 3.5,
                sodiumMg = 1420.0,
                calciumMg = 260.0,
                ironMg = 7.2
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_uk_chicken_royale",
            name = "Chicken Royale",
            brandOrSource = "Burger King (UK)",
            barcode = null,
            servingDescription = "1 burger (217g)",
            servingWeightGrams = 217.0,
            calories = 570,
            proteinGrams = 21.0,
            carbsGrams = 55.0,
            fatGrams = 29.0,
            micros = Micronutrients(
                fiberGrams = 2.8,
                sodiumMg = 1020.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_uk_plant_based_whopper",
            name = "Plant-Based Whopper",
            brandOrSource = "Burger King (UK)",
            barcode = null,
            servingDescription = "1 burger (267g)",
            servingWeightGrams = 267.0,
            calories = 508,
            proteinGrams = 23.0,
            carbsGrams = 54.0,
            fatGrams = 22.0,
            micros = Micronutrients(
                fiberGrams = 4.5,
                sodiumMg = 1080.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1520072959219-c595dc870360?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_uk_bacon_double_cheese",
            name = "Bacon Double Cheeseburger",
            brandOrSource = "Burger King (UK)",
            barcode = null,
            servingDescription = "1 burger (160g)",
            servingWeightGrams = 160.0,
            calories = 462,
            proteinGrams = 28.0,
            carbsGrams = 30.0,
            fatGrams = 26.0,
            micros = Micronutrients(
                fiberGrams = 1.8,
                sodiumMg = 1060.0,
                calciumMg = 190.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_uk_chilli_cheese_bites",
            name = "Chilli Cheese Bites (6 pieces)",
            brandOrSource = "Burger King (UK)",
            barcode = null,
            servingDescription = "6 pieces (105g)",
            servingWeightGrams = 105.0,
            calories = 300,
            proteinGrams = 11.0,
            carbsGrams = 26.0,
            fatGrams = 17.0,
            micros = Micronutrients(
                fiberGrams = 1.5,
                sodiumMg = 720.0,
                calciumMg = 150.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1541592106381-b31e9677c0e5?w=300&q=80"
        ),

        // ====================================================================
        // BURGER KING - PORTUGAL (PT)
        // ====================================================================
        FoodItem(
            id = "ff_bk_pt_double_cheeseburger",
            name = "Double Cheeseburger",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (165g)",
            servingWeightGrams = 165.0,
            calories = 450,
            proteinGrams = 26.0,
            carbsGrams = 30.0,
            fatGrams = 25.0,
            micros = Micronutrients(
                fiberGrams = 1.8,
                sodiumMg = 980.0,
                potassiumMg = 380.0,
                calciumMg = 180.0,
                ironMg = 3.2
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_bacon_double_cheeseburger",
            name = "Bacon Double Cheeseburger",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (175g)",
            servingWeightGrams = 175.0,
            calories = 500,
            proteinGrams = 30.0,
            carbsGrams = 31.0,
            fatGrams = 29.0,
            micros = Micronutrients(
                fiberGrams = 1.8,
                sodiumMg = 1150.0,
                potassiumMg = 420.0,
                calciumMg = 190.0,
                ironMg = 3.4
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_cheeseburger",
            name = "Cheeseburger",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (115g)",
            servingWeightGrams = 115.0,
            calories = 310,
            proteinGrams = 15.0,
            carbsGrams = 29.0,
            fatGrams = 14.0,
            micros = Micronutrients(
                fiberGrams = 1.3,
                sodiumMg = 680.0,
                potassiumMg = 230.0,
                calciumMg = 110.0,
                ironMg = 2.1
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_big_king",
            name = "Big King",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (200g)",
            servingWeightGrams = 200.0,
            calories = 540,
            proteinGrams = 24.0,
            carbsGrams = 41.0,
            fatGrams = 31.0,
            micros = Micronutrients(
                fiberGrams = 2.1,
                sodiumMg = 910.0,
                potassiumMg = 340.0,
                calciumMg = 140.0,
                ironMg = 3.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_double_whopper",
            name = "Double Whopper",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (370g)",
            servingWeightGrams = 370.0,
            calories = 900,
            proteinGrams = 50.0,
            carbsGrams = 51.0,
            fatGrams = 56.0,
            micros = Micronutrients(
                fiberGrams = 3.8,
                sodiumMg = 1320.0,
                potassiumMg = 680.0,
                calciumMg = 90.0,
                ironMg = 6.2
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_long_chicken",
            name = "Long Chicken",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 sanduíche (215g)",
            servingWeightGrams = 215.0,
            calories = 560,
            proteinGrams = 20.0,
            carbsGrams = 50.0,
            fatGrams = 31.0,
            micros = Micronutrients(
                fiberGrams = 2.6,
                sodiumMg = 1080.0,
                potassiumMg = 320.0,
                calciumMg = 45.0,
                ironMg = 2.4
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_king_nuggets",
            name = "King Nuggets (9 unidades)",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "9 unidades (165g)",
            servingWeightGrams = 165.0,
            calories = 370,
            proteinGrams = 18.0,
            carbsGrams = 26.0,
            fatGrams = 21.0,
            micros = Micronutrients(
                fiberGrams = 1.5,
                sodiumMg = 780.0,
                potassiumMg = 290.0,
                calciumMg = 20.0,
                ironMg = 1.1
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_whopper",
            name = "Whopper",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (275g)",
            servingWeightGrams = 275.0,
            calories = 640,
            proteinGrams = 28.0,
            carbsGrams = 50.0,
            fatGrams = 36.0,
            micros = Micronutrients(
                fiberGrams = 3.5,
                sodiumMg = 930.0,
                ironMg = 4.5
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_steakhouse",
            name = "Steakhouse Burger",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (290g)",
            servingWeightGrams = 290.0,
            calories = 790,
            proteinGrams = 34.0,
            carbsGrams = 62.0,
            fatGrams = 45.0,
            micros = Micronutrients(
                fiberGrams = 3.2,
                sodiumMg = 1350.0
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_crispy_chicken",
            name = "Crispy Chicken",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (195g)",
            servingWeightGrams = 195.0,
            calories = 510,
            proteinGrams = 17.0,
            carbsGrams = 52.0,
            fatGrams = 26.0,
            micros = Micronutrients(
                fiberGrams = 2.5,
                sodiumMg = 890.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_batatas_rusticas",
            name = "Batatas King Rústicas (Médias)",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "1 porção (140g)",
            servingWeightGrams = 140.0,
            calories = 345,
            proteinGrams = 4.2,
            carbsGrams = 48.0,
            fatGrams = 15.0,
            micros = Micronutrients(
                fiberGrams = 4.2,
                sodiumMg = 480.0,
                potassiumMg = 620.0
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1576107232684-1279f3908594?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_pt_onion_rings",
            name = "Aros de Cebola / Onion Rings (6 unidades)",
            brandOrSource = "Burger King (Portugal)",
            barcode = null,
            servingDescription = "6 unidades (105g)",
            servingWeightGrams = 105.0,
            calories = 276,
            proteinGrams = 3.2,
            carbsGrams = 34.0,
            fatGrams = 14.0,
            micros = Micronutrients(
                fiberGrams = 2.4,
                sodiumMg = 540.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1639024471287-0351860db52e?w=300&q=80"
        ),

        // ====================================================================
        // BURGER KING - BRAZIL (BR)
        // ====================================================================
        FoodItem(
            id = "ff_bk_br_whopper",
            name = "Whopper",
            brandOrSource = "Burger King (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (290g)",
            servingWeightGrams = 290.0,
            calories = 676,
            proteinGrams = 33.0,
            carbsGrams = 57.0,
            fatGrams = 36.0,
            micros = Micronutrients(
                fiberGrams = 3.4,
                sodiumMg = 990.0,
                ironMg = 4.8
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_br_mega_stacker_2",
            name = "Mega Stacker 2.0",
            brandOrSource = "Burger King (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (350g)",
            servingWeightGrams = 350.0,
            calories = 1125,
            proteinGrams = 65.0,
            carbsGrams = 38.0,
            fatGrams = 79.0,
            micros = Micronutrients(
                fiberGrams = 2.1,
                sodiumMg = 1850.0,
                calciumMg = 320.0
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_br_cheddar_duplo",
            name = "BK Cheddar Duplo com Bacon",
            brandOrSource = "Burger King (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (230g)",
            servingWeightGrams = 230.0,
            calories = 710,
            proteinGrams = 42.0,
            carbsGrams = 33.0,
            fatGrams = 46.0,
            micros = Micronutrients(
                fiberGrams = 1.9,
                sodiumMg = 1420.0,
                calciumMg = 290.0
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_br_chicken_crisp",
            name = "Chicken Crisp",
            brandOrSource = "Burger King (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (210g)",
            servingWeightGrams = 210.0,
            calories = 595,
            proteinGrams = 22.0,
            carbsGrams = 54.0,
            fatGrams = 32.0,
            micros = Micronutrients(
                fiberGrams = 2.6,
                sodiumMg = 1100.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_bk_br_shake_doce_leite",
            name = "BK Shake Doce de Leite",
            brandOrSource = "Burger King (Brasil)",
            barcode = null,
            servingDescription = "1 copo (300g)",
            servingWeightGrams = 300.0,
            calories = 480,
            proteinGrams = 9.2,
            carbsGrams = 82.0,
            fatGrams = 12.0,
            micros = Micronutrients(
                calciumMg = 280.0,
                sodiumMg = 240.0
            ),
            nutriScore = "E",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=300&q=80"
        ),

        // ====================================================================
        // KFC - UNITED KINGDOM (UK)
        // ====================================================================
        FoodItem(
            id = "ff_kfc_uk_original_breast",
            name = "Original Recipe Chicken Breast Piece",
            brandOrSource = "KFC (UK)",
            barcode = null,
            servingDescription = "1 piece (160g)",
            servingWeightGrams = 160.0,
            calories = 340,
            proteinGrams = 37.0,
            carbsGrams = 10.0,
            fatGrams = 17.0,
            micros = Micronutrients(
                fiberGrams = 1.2,
                sodiumMg = 850.0,
                ironMg = 1.4
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1513639776629-7b61b0ac49cb?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_uk_original_drumstick",
            name = "Original Recipe Chicken Drumstick",
            brandOrSource = "KFC (UK)",
            barcode = null,
            servingDescription = "1 drumstick (60g)",
            servingWeightGrams = 60.0,
            calories = 135,
            proteinGrams = 14.0,
            carbsGrams = 4.5,
            fatGrams = 7.0,
            micros = Micronutrients(
                fiberGrams = 0.4,
                sodiumMg = 330.0,
                ironMg = 0.7
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_uk_zinger_burger",
            name = "Zinger Burger",
            brandOrSource = "KFC (UK)",
            barcode = null,
            servingDescription = "1 burger (185g)",
            servingWeightGrams = 185.0,
            calories = 450,
            proteinGrams = 27.0,
            carbsGrams = 43.0,
            fatGrams = 19.0,
            micros = Micronutrients(
                fiberGrams = 2.6,
                sodiumMg = 820.0,
                ironMg = 2.1
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_uk_hot_wings_3pc",
            name = "Hot Wings (3 pieces)",
            brandOrSource = "KFC (UK)",
            barcode = null,
            servingDescription = "3 wings (96g)",
            servingWeightGrams = 96.0,
            calories = 230,
            proteinGrams = 17.0,
            carbsGrams = 11.0,
            fatGrams = 13.0,
            micros = Micronutrients(
                fiberGrams = 0.9,
                sodiumMg = 560.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1527477321055-43615862e771?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_uk_gravy_regular",
            name = "KFC Signature Gravy (Regular)",
            brandOrSource = "KFC (UK)",
            barcode = null,
            servingDescription = "1 pot (112g)",
            servingWeightGrams = 112.0,
            calories = 115,
            proteinGrams = 1.8,
            carbsGrams = 12.5,
            fatGrams = 6.4,
            micros = Micronutrients(
                fiberGrams = 0.5,
                sodiumMg = 720.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_uk_regular_fries",
            name = "KFC Signature Fries (Regular)",
            brandOrSource = "KFC (UK)",
            barcode = null,
            servingDescription = "1 portion (115g)",
            servingWeightGrams = 115.0,
            calories = 250,
            proteinGrams = 3.4,
            carbsGrams = 35.0,
            fatGrams = 10.5,
            micros = Micronutrients(
                fiberGrams = 3.1,
                sodiumMg = 260.0
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1576107232684-1279f3908594?w=300&q=80"
        ),

        // ====================================================================
        // KFC - PORTUGAL (PT)
        // ====================================================================
        FoodItem(
            id = "ff_kfc_pt_torre_zinger",
            name = "Torre Zinger / Tower Zinger Burger",
            brandOrSource = "KFC (Portugal)",
            barcode = null,
            servingDescription = "1 hambúrguer (245g)",
            servingWeightGrams = 245.0,
            calories = 625,
            proteinGrams = 33.0,
            carbsGrams = 58.0,
            fatGrams = 29.0,
            micros = Micronutrients(
                fiberGrams = 3.5,
                sodiumMg = 1180.0,
                ironMg = 2.8
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_pt_boxmaster",
            name = "Boxmaster Original",
            brandOrSource = "KFC (Portugal)",
            barcode = null,
            servingDescription = "1 wrap (275g)",
            servingWeightGrams = 275.0,
            calories = 650,
            proteinGrams = 34.0,
            carbsGrams = 59.0,
            fatGrams = 31.0,
            micros = Micronutrients(
                fiberGrams = 4.0,
                sodiumMg = 1290.0,
                calciumMg = 180.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_pt_tiras_crocantes_3pc",
            name = "Tiras de Frango Crocante / Crispy Tenders (3 unidades)",
            brandOrSource = "KFC (Portugal)",
            barcode = null,
            servingDescription = "3 tiras (115g)",
            servingWeightGrams = 115.0,
            calories = 265,
            proteinGrams = 25.0,
            carbsGrams = 13.0,
            fatGrams = 12.5,
            micros = Micronutrients(
                fiberGrams = 1.1,
                sodiumMg = 580.0,
                ironMg = 1.2
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_pt_pedaco_original",
            name = "Pedaço de Frango Receita Original",
            brandOrSource = "KFC (Portugal)",
            barcode = null,
            servingDescription = "1 pedaço (125g)",
            servingWeightGrams = 125.0,
            calories = 260,
            proteinGrams = 22.0,
            carbsGrams = 8.5,
            fatGrams = 15.0,
            micros = Micronutrients(
                fiberGrams = 0.8,
                sodiumMg = 620.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1513639776629-7b61b0ac49cb?w=300&q=80"
        ),

        // ====================================================================
        // KFC - BRAZIL (BR)
        // ====================================================================
        FoodItem(
            id = "ff_kfc_br_sanduiche_coronel",
            name = "Sanduíche Coronel Crispy",
            brandOrSource = "KFC (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (220g)",
            servingWeightGrams = 220.0,
            calories = 580,
            proteinGrams = 32.0,
            carbsGrams = 51.0,
            fatGrams = 27.0,
            micros = Micronutrients(
                fiberGrams = 2.4,
                sodiumMg = 1120.0,
                ironMg = 2.4
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_br_kentucky_burger",
            name = "Kentucky Chicken Burger",
            brandOrSource = "KFC (Brasil)",
            barcode = null,
            servingDescription = "1 sanduíche (205g)",
            servingWeightGrams = 205.0,
            calories = 540,
            proteinGrams = 29.0,
            carbsGrams = 48.0,
            fatGrams = 25.0,
            micros = Micronutrients(
                fiberGrams = 2.2,
                sodiumMg = 1050.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_br_pedaco_crocante_sobrecoxa",
            name = "Pedaço de Frango Crocante (Sobrecoxa)",
            brandOrSource = "KFC (Brasil)",
            barcode = null,
            servingDescription = "1 sobrecoxa (130g)",
            servingWeightGrams = 130.0,
            calories = 310,
            proteinGrams = 21.0,
            carbsGrams = 12.0,
            fatGrams = 20.0,
            micros = Micronutrients(
                fiberGrams = 0.8,
                sodiumMg = 740.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1513639776629-7b61b0ac49cb?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_br_tirinhas_crocantes_3pc",
            name = "Tirinhas de Frango Crocante (3 unidades)",
            brandOrSource = "KFC (Brasil)",
            barcode = null,
            servingDescription = "3 tirinhas (105g)",
            servingWeightGrams = 105.0,
            calories = 245,
            proteinGrams = 24.0,
            carbsGrams = 11.0,
            fatGrams = 11.5,
            micros = Micronutrients(
                fiberGrams = 1.0,
                sodiumMg = 520.0
            ),
            nutriScore = "C",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        ),
        FoodItem(
            id = "ff_kfc_br_popcorn_chicken",
            name = "Pipoca de Frango / Popcorn Chicken",
            brandOrSource = "KFC (Brasil)",
            barcode = null,
            servingDescription = "1 porção (150g)",
            servingWeightGrams = 150.0,
            calories = 380,
            proteinGrams = 23.0,
            carbsGrams = 28.0,
            fatGrams = 20.0,
            micros = Micronutrients(
                fiberGrams = 1.5,
                sodiumMg = 890.0
            ),
            nutriScore = "D",
            isVerified = true,
            category = "Fast Food 🍔",
            imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&q=80"
        )
    )
}
