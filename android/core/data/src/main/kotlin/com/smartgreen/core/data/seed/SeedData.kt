package com.smartgreen.core.data.seed

import com.smartgreen.core.model.CartSource
import com.smartgreen.core.model.Category
import com.smartgreen.core.model.Dish
import com.smartgreen.core.model.FilterChip
import com.smartgreen.core.model.Kitchen
import com.smartgreen.core.model.Membership
import com.smartgreen.core.model.Order
import com.smartgreen.core.model.OrderLine
import com.smartgreen.core.model.OrderStatus
import com.smartgreen.core.model.Product
import com.smartgreen.core.model.PromoTile
import com.smartgreen.core.model.UserProfile

private fun unsplash(id: String, w: Int = 600) =
    "https://images.unsplash.com/$id?auto=format&fit=crop&w=$w&q=80"

/** Demo catalogue. Everything here is mock data intended to be replaced by an API. */
internal object SeedData {

    val promoTiles = listOf(
        PromoTile("p1", "Get", "60% OFF", unsplash("photo-1512621776951-a57141f2eefd", 300)),
        PromoTile("p2", "Min.", "₹100 OFF", unsplash("photo-1540420773420-3366772f4999", 300)),
        PromoTile("p3", "Get A", "Free Salad", unsplash("photo-1546069901-ba9599a7e63c", 300)),
        PromoTile("p4", "Win", "₹500 Cash", unsplash("photo-1567306226416-28f0efdc88ce", 300)),
    )

    val foodFilters = listOf(
        FilterChip("all", "All"),
        FilterChip("99", "₹99 Store"),
        FilterChip("offers", "Offers"),
        FilterChip("bolt", "Quick", badge = "15 MIN"),
        FilterChip("tiffin", "Tiffin"),
        FilterChip("healthy", "Healthy"),
    )

    val kitchens = listOf(
        Kitchen("k1", "Aai's Kitchen", "Maharashtrian", "Kothrud", 4.5, "15-20 mins",
            "ITEMS", "AT ₹49", unsplash("photo-1585937421612-70a008356fbe"), isAd = true, isMember = true, fastDelivery = true),
        Kitchen("k2", "Green Bowl Co.", "Salads · Bowls", "Deccan", 4.3, "20-25 mins",
            "60% OFF", "UPTO ₹120", unsplash("photo-1512621776951-a57141f2eefd"), isMember = true),
        Kitchen("k3", "Tiffin Tales", "North Indian", "Shivajinagar", 4.1, "30-35 mins",
            "60% OFF", "UPTO ₹140", unsplash("photo-1546069901-ba9599a7e63c"), isPureVeg = false),
        Kitchen("k4", "Sprout & Co.", "Healthy · Protein", "Baner", 4.6, "20-25 mins",
            "ITEMS", "AT ₹129", unsplash("photo-1540420773420-3366772f4999"), isAd = true, fastDelivery = true),
        Kitchen("k5", "Poha Point", "Breakfast", "Deccan", 4.4, "10-15 mins",
            "FLAT ₹50 OFF", "ABOVE ₹199", unsplash("photo-1601050690597-df0568f70950"), fastDelivery = true),
    )

    val dishes = listOf(
        Dish("d1", "k5", "Poha Point", "Indori Poha", "Light, lemony flattened rice.", 29, 40, 4.4, "1.4K+",
            unsplash("photo-1601050690597-df0568f70950")),
        Dish("d2", "k1", "Aai's Kitchen", "Varan Bhaat Thali", "Dal, rice, ghee, pickle.", 99, 160, 4.6, "62",
            unsplash("photo-1585937421612-70a008356fbe")),
        Dish("d3", "k5", "Poha Point", "Tarri Pohe", "Spicy Nagpur style.", 29, 45, 4.6, "428",
            unsplash("photo-1567620905732-2d1ec7ab7445")),
        Dish("d4", "k2", "Green Bowl Co.", "Sprout Power Bowl", "Moong, chana, veggies.", 99, 179, 4.5, "310",
            unsplash("photo-1540420773420-3366772f4999")),
        Dish("d5", "k2", "Green Bowl Co.", "Garden Salad", "Seasonal greens, lemon dressing.", 149, 199, 4.3, "120",
            unsplash("photo-1512621776951-a57141f2eefd")),
        Dish("d6", "k3", "Tiffin Tales", "Paneer Tiffin", "Paneer sabzi, 3 roti, salad.", 179, 220, 4.2, "88",
            unsplash("photo-1546069901-ba9599a7e63c")),
        Dish("d7", "k4", "Sprout & Co.", "Protein Chaat", "Chana, sprouts, pomegranate.", 79, 120, 4.7, "540",
            unsplash("photo-1512621776951-a57141f2eefd")),
        Dish("d9", "k4", "Sprout & Co.", "Moong Sprout Salad", "Moong, cucumber, lemon.", 99, 140, 4.5, "212",
            unsplash("photo-1540420773420-3366772f4999")),
        Dish("d10", "k3", "Tiffin Tales", "Egg Curry Tiffin", "Egg curry, rice, salad.", 159, 199, 4.1, "64",
            unsplash("photo-1585937421612-70a008356fbe"), isVeg = false),
        Dish("d8", "k1", "Aai's Kitchen", "Kids Veg Tiffin", "Mini paratha, veg, fruit.", 89, 130, 4.8, "75",
            unsplash("photo-1567306226416-28f0efdc88ce")),
    )

    val mindCategories = listOf(
        Category("c1", "Thali", unsplash("photo-1585937421612-70a008356fbe", 200)),
        Category("c2", "Salad", unsplash("photo-1512621776951-a57141f2eefd", 200)),
        Category("c3", "Poha", unsplash("photo-1601050690597-df0568f70950", 200)),
        Category("c4", "Sprouts", unsplash("photo-1540420773420-3366772f4999", 200)),
        Category("c5", "Fruit", unsplash("photo-1567306226416-28f0efdc88ce", 200)),
        Category("c6", "Tiffin", unsplash("photo-1546069901-ba9599a7e63c", 200)),
    )

    val products = listOf(
        Product("m1", "Cucumber", "Kakdi", "500 g", 29, 41, "₹5.8/100 g", "20 MINS",
            unsplash("photo-1587411768638-ec71f8e33b78"), tag = "TRENDING"),
        Product("m2", "Indian Tomato", "Tamata", "500 g", 17, 25, "₹3.4/100 g", "20 MINS",
            unsplash("photo-1592924357228-91a4daadcfea")),
        Product("m3", "Onion", "Kanda", "1 kg", 67, 90, "₹6.7/100 g", "20 MINS",
            unsplash("photo-1618512496248-a07fe83aa8cb")),
        Product("m4", "Potato", "Batata", "1 kg", 33, 48, "₹3.3/100 g", "20 MINS",
            unsplash("photo-1518977676601-b53f82aba655")),
        Product("m5", "Carrot", "Gajar", "500 g", 26, 35, "₹5.2/100 g", "20 MINS",
            unsplash("photo-1598170845058-32b9d6a5da37")),
        Product("m6", "Coriander", "Kothimbir", "1 bunch", 12, 20, "₹12/bunch", "20 MINS",
            unsplash("photo-1459411621453-7b03977f4bfc")),
        Product("m7", "Banana", "Keli", "6 pcs", 42, 55, "₹7/pc", "20 MINS",
            unsplash("photo-1571771894821-ce9b6c11b08e"), tag = "FRESH"),
        Product("m8", "Moong Sprouts", "Mod", "200 g", 35, 48, "₹17.5/100 g", "20 MINS",
            unsplash("photo-1540420773420-3366772f4999")),
    )

    val martCategories = listOf(
        Category("f1", "Vegetables", unsplash("photo-1563565375-f3fdfdbefa83", 300)),
        Category("f2", "Fruits", unsplash("photo-1557800636-894a64c1696f", 300)),
        Category("f3", "Staples", unsplash("photo-1586201375761-83865001e31c", 300)),
        Category("f4", "Sprouts", unsplash("photo-1540420773420-3366772f4999", 300)),
        Category("f5", "Leafy", unsplash("photo-1576045057995-568f588f82fb", 300)),
        Category("f6", "Oils", unsplash("photo-1474979266404-7eaacbcd87c5", 300)),
    )

    val profile = UserProfile(
        name = "Ananya Rao",
        phone = "+91 - 98765 43210",
        email = "ananya.demo@smartgreen.app",
        addressTitle = "Deccan Gymkhana",
        addressLine = "12 Palm Grove, Deccan Gymkhana, Pune",
        membership = Membership("Green One", active = true, savedAmount = 58, days = 76),
    )

    val pastOrders = listOf(
        Order("SG100001", CartSource.Food, "Aai's Kitchen", "Kothrud",
            unsplash("photo-1585937421612-70a008356fbe", 200),
            listOf(
                OrderLine("d2", "Varan Bhaat Thali", 2, 99),
                OrderLine("d8", "Kids Veg Tiffin", 1, 89),
                OrderLine("d1", "Indori Poha", 1, 29),
            ),
            340, "October 3, 12:53 PM", OrderStatus.Delivered, foodRating = 0, deliveryRating = 5),
        Order("SG100002", CartSource.Mart, "Smart Green Farm Mart", "Deccan",
            unsplash("photo-1592924357228-91a4daadcfea", 200),
            listOf(OrderLine("m2", "Indian Tomato", 2, 17), OrderLine("m3", "Onion", 1, 67)),
            131, "September 28, 7:10 PM", OrderStatus.Delivered, foodRating = 4, deliveryRating = 4),
    )
}
