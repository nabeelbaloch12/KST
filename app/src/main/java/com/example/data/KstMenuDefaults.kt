package com.example.data

object KstMenuDefaults {
    const val DEFAULT_WHATSAPP_NUMBER = "923312453409"
    const val DEFAULT_QR_BASE_URL = "https://kstfoods.app/menu"
    const val RESTAURANT_NAME = "KST FOODS"
    const val RESTAURANT_ADDRESS = "Saima Green Velly, Jam Goth, Malir, Karachi"

    val CATEGORIES = listOf(
        "Deals",
        "Fries",
        "Burgers",
        "Rolls",
        "Broast",
        "Sandwich",
        "Chinese",
        "BBQ",
        "Karahi",
        "Pizza",
        "Nan & Sides",
        "Drinks"
    )

    fun buildDefaultMenu(): List<MenuItemEntity> {
        var order = 0
        fun item(
            category: String,
            name: String,
            price: Int,
            halfPrice: Int? = null,
            description: String = "",
            featured: Boolean = false
        ): MenuItemEntity = MenuItemEntity(
            name = name,
            category = category,
            price = price,
            halfPrice = halfPrice,
            description = description,
            available = true,
            sortOrder = order++,
            featured = featured
        )

        return listOf(
            // Deals (12)
            item("Deals", "Deal 01", 420, description = "1 Chicken burger, 1 Chicken roll, Fries & Coleslaw"),
            item("Deals", "Deal 02", 740, description = "1 Chicken tikka leg, 2 small Paratha, 1 Beef burger, Fries & Coleslaw, Salad & chatni"),
            item("Deals", "Deal 03", 490, description = "1 Junior zinger, 1 Mayo roll, Fries & Coleslaw"),
            item("Deals", "Deal 04", 640, description = "1 Zinger burger, Half club sandwich, Fries & Coleslaw, 300 ml drink", featured = true),
            item("Deals", "Deal 05", 750, description = "1 Tikka chest, 1 Chicken roll, 2 small Paratha, Salad & chatni, 300 ml drink"),
            item("Deals", "Deal 06", 860, description = "1 Qtr leg, 1 Junior zinger, Fries & Coleslaw, 500 ml drink"),
            item("Deals", "Deal 07", 850, description = "5 chicken roll"),
            item("Deals", "Deal 08", 860, description = "1 Zinger, Half beef gola kabab, 2 small Paratha, Fries & Coleslaw, 300 ml drink"),
            item("Deals", "Deal 09", 1160, description = "1 Tikka leg, 1 Beef seekh kabab, 3 small Paratha, Salad & chatni, 500 ml drink"),
            item("Deals", "Deal 10", 1350, description = "3 zinger burger, Fries & Coleslaw, 1 liter drink", featured = true),
            item("Deals", "Family Deal 1", 2460, description = "1 Tikka leg, 1 Tikka chest, Half plate chicken Malai boti, Half plate beef boti, Half plate beef gola kabab, Half plate chicken reshmi kabab, 6 small Parathy, Salad & chatni + raita, 1 jumbo drink", featured = true),
            item("Deals", "Family Deal 2", 2530, description = "2 zinger burger, Half broast, 1 club sandwich, 1 beef burger, Fries & coleslaw, 1 jumbo drink", featured = true),

            // Fries (6)
            item("Fries", "Plain fries", 150, description = "Golden crisp potato fries"),
            item("Fries", "Masala fries", 200, description = "Spiced signature house masala fries"),
            item("Fries", "Loaded fries small", 300, description = "Crispy fries topped with cheese & sauces"),
            item("Fries", "Loaded fries large", 550, description = "Sharing tray of loaded cheesy fries", featured = true),
            item("Fries", "Pizza fries small", 350, description = "Oven-baked fries with pizza sauce, chicken & cheese"),
            item("Fries", "Pizza fries large", 600, description = "Large oven-baked cheesy pizza fries"),

            // Burgers (8)
            item("Burgers", "Chicken burger", 280, description = "Classic grilled chicken patty with signature mayo"),
            item("Burgers", "Chicken cheese burger", 320, description = "Grilled chicken patty crowned with melted cheddar"),
            item("Burgers", "Beef burger", 300, description = "Juicy seasoned beef patty with crisp lettuce"),
            item("Burgers", "Beef cheese burger", 340, description = "Double-layered beef patty with cheddar melt"),
            item("Burgers", "Zinger burger", 400, description = "Crispy golden chicken fillet & house sauce", featured = true),
            item("Burgers", "Zinger cheese burger", 450, description = "Crispy zinger fillet drenched in melted cheese"),
            item("Burgers", "Jumbo Zinger burger", 700, description = "Grand double-decker crispy zinger feast", featured = true),
            item("Burgers", "Junior Zinger burger", 320, description = "Compact crispy zinger crunch"),

            // Rolls (10)
            item("Rolls", "Chicken chutney roll", 180, description = "Charcoal chicken wrapped with fresh green chutney"),
            item("Rolls", "Chicken Mayo roll", 200, description = "Juicy chicken wrapped with creamy garlic mayo"),
            item("Rolls", "Chicken Cheese roll", 250, description = "Tender chicken & melted cheese paratha roll"),
            item("Rolls", "Chicken Malai boti roll", 230, description = "Creamy grilled malai boti wrapped in flaky paratha"),
            item("Rolls", "Chicken kabab roll", 200, description = "Smoky chicken seekh kabab roll"),
            item("Rolls", "Beef boti roll", 200, description = "Spiced charcoal beef boti roll"),
            item("Rolls", "Beef boti cheese roll", 250, description = "Beef boti layered with melted cheese"),
            item("Rolls", "Beef kabab roll", 220, description = "Charcoal beef kabab with house chutney"),
            item("Rolls", "Zinger roll", 300, description = "Crispy zinger strips rolled with creamy sauces"),
            item("Rolls", "Kst special roll", 350, description = "House chef's signature loaded jumbo roll", featured = true),

            // Broast (6)
            item("Broast", "Qtr broast leg", 400, description = "Crispy quarter leg piece with fries & bun"),
            item("Broast", "Qtr broast chest", 450, description = "Crispy quarter chest piece with fries & bun"),
            item("Broast", "Half broast", 800, description = "4-piece golden crispy broast platter", featured = true),
            item("Broast", "Full broast", 1600, description = "8-piece family crispy broast platter"),
            item("Broast", "Injectit broast", 550, description = "Flavor-infused juicy injected crispy broast", featured = true),
            item("Broast", "Mayo broast", 500, description = "Crispy broast drizzled in creamy garlic mayo"),

            // Sandwich (6)
            item("Sandwich", "Chicken sandwich", 300, description = "Toasted chicken sandwich with coleslaw"),
            item("Sandwich", "Chicken cheese sandwich", 350, description = "Grilled chicken & melted cheese layers"),
            item("Sandwich", "Club sandwich", 400, description = "Triple-decker classic club with fries"),
            item("Sandwich", "Club cheese sandwich", 450, description = "Triple-decker club with rich cheddar cheese"),
            item("Sandwich", "B.B.Q club sandwich", 500, description = "Smoky charcoal BBQ chicken club", featured = true),
            item("Sandwich", "Crispy club sandwich", 500, description = "Golden crispy fillet triple-decker club"),

            // Chinese (5)
            item("Chinese", "Egg Fried rice", 350, description = "Wok-tossed fragrant rice with scrambled egg"),
            item("Chinese", "Chicken fried rice", 450, description = "Classic wok-seared chicken fried rice"),
            item("Chinese", "Chicken Manchurian with rice", 750, description = "Tangy crimson gravy chicken served with fried rice", featured = true),
            item("Chinese", "Shashlik chicken with rice", 750, description = "Savory bell-pepper chicken shashlik with rice"),
            item("Chinese", "Chicken chow mein", 600, description = "Stir-fried noodles with seared chicken & veggies"),

            // BBQ (13)
            item("BBQ", "Chicken Tikka leg", 380, description = "Classic smoky charcoal grilled leg piece"),
            item("BBQ", "Chicken Tikka chest", 420, description = "Juicy marinated charcoal chest piece"),
            item("BBQ", "Chicken Malai Tikka", 480, description = "Velvety cream-marinated charcoal tikka"),
            item("BBQ", "Chicken Malai boti", 550, description = "Melt-in-mouth boneless creamy malai boti", featured = true),
            item("BBQ", "Chicken bihari boti", 550, description = "Fiery traditional Bihari spice boneless boti"),
            item("BBQ", "Chicken reshmi kabab", 550, description = "Silky tender minced chicken skewers"),
            item("BBQ", "Chicken Balochi Tikka", 550, description = "Bold Balochi spice charcoal roasted tikka"),
            item("BBQ", "Chicken green Tikka", 480, description = "Herb & green chili marinated charcoal tikka"),
            item("BBQ", "Chicken green boti", 600, description = "Tender green herb boneless skewers"),
            item("BBQ", "Chicken Gola kabab", 600, description = "Smoky spiced chicken gola kababs"),
            item("BBQ", "Beef behari boti", 600, description = "Slow-marinated tender charcoal beef Bihari boti", featured = true),
            item("BBQ", "Beef seekh kabab", 550, description = "Flame-grilled spiced beef seekh skewers"),
            item("BBQ", "Beef Gola kabab", 600, description = "Juicy charcoal-seared beef gola kababs"),

            // Karahi (10 with Full/Half variants)
            item("Karahi", "Chicken shahi karahi", 2100, halfPrice = 1100, description = "Rich tomato & butter royal wok karahi"),
            item("Karahi", "Chicken white karahi", 2300, halfPrice = 1200, description = "Silky cream, black pepper & ginger karahi", featured = true),
            item("Karahi", "Chicken Balochi karahi", 2300, halfPrice = 1200, description = "High-flame garlic & crushed chili Balochi karahi"),
            item("Karahi", "Chicken green Karahi", 2400, halfPrice = 1300, description = "Fresh coriander & green chili aromatic karahi"),
            item("Karahi", "Chicken handi", 2600, halfPrice = 1350, description = "Boneless slow-simmered clay pot handi"),
            item("Karahi", "Chicken makhni handi", 3200, halfPrice = 1650, description = "Luxurious butter & cream boneless handi", featured = true),
            item("Karahi", "Chicken green handi", 2800, halfPrice = 1450, description = "Creamy green herb boneless handi"),
            item("Karahi", "Mutton shahi karahi", 4000, halfPrice = 2100, description = "Tender mutton slow-cooked in royal shahi masala"),
            item("Karahi", "Mutton white karahi", 4200, halfPrice = 2200, description = "Signature creamy peppercorn mutton karahi", featured = true),
            item("Karahi", "Mutton Balochi karahi", 4200, halfPrice = 2200, description = "Fiery charcoal-kissed Balochi mutton karahi"),

            // Pizza (3)
            item("Pizza", "Small Pizza", 300, description = "Personal stone-baked cheesy pizza"),
            item("Pizza", "Medium Pizza", 500, description = "Sharing size loaded artisan pizza"),
            item("Pizza", "Large Pizza", 700, description = "Grand family stone-baked pizza", featured = true),

            // Nan & Sides (7)
            item("Nan & Sides", "Pori Paratha large", 100, description = "Flaky golden fried puri paratha"),
            item("Nan & Sides", "Pori Paratha small", 50, description = "Crisp mini puri paratha"),
            item("Nan & Sides", "Chapati", 20, description = "Fresh whole-wheat tandoori chapati"),
            item("Nan & Sides", "Nan", 25, description = "Hot clay-oven tandoori naan"),
            item("Nan & Sides", "Roghni Nan", 80, description = "Butter-brushed sesame roghni naan"),
            item("Nan & Sides", "Green Salaad", 80, description = "Fresh garden salad platter"),
            item("Nan & Sides", "Raita", 80, description = "Chilled mint & cumin yogurt raita"),

            // Cold Drinks & Beverages (12)
            item("Drinks", "Mint margarita", 300, description = "Chilled crushed lime & fresh mint mocktail", featured = true),
            item("Drinks", "Can", 100, description = "Chilled 250ml soft drink can"),
            item("Drinks", "300 ml", 90, description = "Chilled 300ml bottle"),
            item("Drinks", "500 ml", 120, description = "Chilled 500ml bottle"),
            item("Drinks", "1 liter", 180, description = "Chilled 1L sharing bottle"),
            item("Drinks", "1.5 liter", 220, description = "Chilled 1.5L family bottle"),
            item("Drinks", "Jumbo", 280, description = "Chilled jumbo sharing bottle"),
            item("Drinks", "Juice", 80, description = "Refreshing chilled fruit juice"),
            item("Drinks", "Pakola", 120, description = "Iconic Pakistani ice cream soda"),
            item("Drinks", "Water small", 60, description = "Chilled mineral water small"),
            item("Drinks", "Water large", 120, description = "Chilled mineral water large"),
            item("Drinks", "Tea", 100, description = "Hot spiced karak chai")
        )
    }
}
