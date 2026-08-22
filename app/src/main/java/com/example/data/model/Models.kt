package com.example.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val category: String = "General",
    val price: Double = 0.0,
    val mrp: Double = 0.0,
    val stock: Int = 0,
    val img: String = "",
    val desc: String = ""
)

data class FlashSaleConfig(
    val title: String = "MEGA FLASH SALE - UP TO 80% OFF!",
    val subtitle: String = "Grab amazing discounts on top electronics, smartwatches & accessories at Prasad Kheda!"
)

data class FlashSaleItem(
    val id: String = "",
    val name: String = "",
    val desc: String = "",
    val mrp: Double = 0.0,
    val salePrice: Double = 0.0,
    val qty: Int = 0,
    val img: String = ""
)

data class CartItem(
    val id: String,
    val name: String,
    val price: Double,
    val qty: Int = 1,
    val img: String = "",
    val isFlashSale: Boolean = false
)

data class OrderCustomer(
    val name: String = "",
    val phone: String = "",
    val address: String = ""
)

data class OrderItem(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val qty: Int = 1,
    val img: String = ""
)

data class Order(
    val id: String = "",
    val customer: OrderCustomer = OrderCustomer(),
    val items: List<OrderItem> = emptyList(),
    val total: Double = 0.0,
    val status: String = "Pending", // Pending, Packed, Shipped, Delivered, Cancelled
    val rider: String = "Unassigned",
    val cashStatus: String = "Pending", // Pending, To Be Handover, Approval Pending, Collected (Handover)
    val collectedAmount: Double = 0.0,
    val paymentMethod: String = "Prepaid UPI", // Prepaid UPI, COD, WhatsApp
    val paymentStatus: String = "Payment Pending", // Payment Pending, Payment Submitted, Verification Pending, Paid, Payment Failed, Payment Rejected
    val utrRef: String = "",
    val date: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class ServiceToken(
    val tokenNo: String = "",
    val name: String = "",
    val phone: String = "",
    val reason: String = "",
    val status: String = "Waiting", // Waiting, Serving, Completed
    val date: String = ""
)

data class TravelBooking(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val route: String = "",
    val vehicle: String = "Not Assigned Yet",
    val driver: String = "Not Assigned Yet",
    val status: String = "Pending", // Pending, Confirmed, Completed
    val date: String = ""
)

data class RateCardItem(
    val name: String = "",
    val category: String = "",
    val fee: String = ""
)

data class Coupon(
    val code: String = "",
    val discount: Int = 0
)

data class StaffMember(
    val name: String = "",
    val user: String = "",
    val pass: String = "",
    val role: String = "staff", // admin, staff, rider
    val status: String = "Active"
)

data class ChatMessage(
    val id: String = "",
    val sender: String = "customer", // customer, admin, staff
    val name: String = "Customer",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val customerKey: String = ""
)

data class CustomerAccount(
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val pass: String = ""
)

data class StaffSession(
    val user: String = "",
    val name: String = "",
    val role: String = "staff",
    val timestamp: Long = System.currentTimeMillis()
)

sealed class StaffAuthResult {
    data class Success(val user: String, val name: String, val role: String) : StaffAuthResult()
    data class Failure(val message: String) : StaffAuthResult()
}

