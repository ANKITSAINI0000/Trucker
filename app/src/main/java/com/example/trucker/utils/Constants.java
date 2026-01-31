package com.example.trucker.utils;
public class Constants {
    // ==================== FIREBASE COLLECTIONS ====================
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_TRUCKS = "trucks";
    public static final String COLLECTION_BOOKINGS = "bookings";
    public static final String COLLECTION_BILTY = "bilty";
    public static final String COLLECTION_CHATS = "chats";
    // ==================== USER ROLES ====================
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_VENDOR = "vendor";
    public static final String ROLE_CONSUMER = "consumer";
    // ==================== USER STATUS ====================
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_BLOCKED = "blocked";
    public static final String STATUS_PENDING = "pending";
    // ==================== TRUCK STATUS ====================
    public static final String TRUCK_AVAILABLE = "available";
    public static final String TRUCK_BOOKED = "booked";
    public static final String TRUCK_IN_TRANSIT = "in_transit";
    public static final String TRUCK_MAINTENANCE = "maintenance";
    // ==================== TRUCK TYPES ====================
    public static final String TRUCK_MINI = "mini";
    public static final String TRUCK_MEDIUM = "medium";
    public static final String TRUCK_LARGE = "large";
    public static final String TRUCK_TRAILER = "trailer";
    // ==================== BOOKING STATUS ====================
    public static final String BOOKING_PENDING = "pending";
    public static final String BOOKING_CONFIRMED = "confirmed";
    public static final String BOOKING_IN_TRANSIT = "in_transit";
    public static final String BOOKING_DELIVERED = "delivered";
    public static final String BOOKING_CANCELLED = "cancelled";
    // ==================== PAYMENT STATUS ====================
    public static final String PAYMENT_PENDING = "pending";
    public static final String PAYMENT_PAID = "paid";
    public static final String PAYMENT_FAILED = "failed";
    // ==================== INTENT KEYS ====================
    public static final String INTENT_USER = "user";
    public static final String INTENT_TRUCK = "truck";
    public static final String INTENT_BOOKING = "booking";
    public static final String INTENT_BILTY = "bilty";
    public static final String INTENT_IS_NEW_USER = "is_new_user";
    public static final String INTENT_PHONE = "phone";
    public static final String INTENT_ROLE = "role";
    public static final String INTENT_VERIFICATION_ID = "verification_id";
    // ==================== SHARED PREF KEYS ====================
    public static final String KEY_USER = "user";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_FCM_TOKEN = "fcm_token";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_PHONE = "user_phone";
    // ==================== NOTIFICATION CHANNELS ====================
    public static final String CHANNEL_BOOKING = "booking_channel";
    public static final String CHANNEL_CHAT = "chat_channel";
    public static final String CHANNEL_GENERAL = "general_channel";
    // ==================== MISC ====================
    public static final int OTP_TIMEOUT = 60;
    public static final int MAX_TRUCKS_PER_VENDOR = 10;
    public static final double DEFAULT_PRICE_PER_KM = 15.0;
}
