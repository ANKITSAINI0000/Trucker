package com.example.trucker.activities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.trucker.R;
import com.example.trucker.adapters.ChatAdapter;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Booking;
import com.example.trucker.models.ChatMessage;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
public class ChatActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EditText etMessage;
    private ImageButton btnSend;
    private TextView tvTyping;
    private View btnBack;
    private TextView tvTitle;
    private ChatAdapter adapter;
    private List<ChatMessage> messageList;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    // Conversation State
    private ConversationState currentState = ConversationState.IDLE;
    private Map<String, String> sessionData = new HashMap<>();
    // Intent Patterns
    private Map<String, Pattern> intentPatterns;
    private Handler handler = new Handler(Looper.getMainLooper());
    public enum ConversationState {
        IDLE,
        BOOKING_PICKUP,
        BOOKING_DROP,
        BOOKING_DATE,
        BOOKING_GOODS,
        BOOKING_CONFIRM,
        TRACK_BOOKING
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        initViews();
        initFirebase();
        initIntentPatterns();
        setupRecyclerView();
        setupListeners();
        // Send welcome message
        sendWelcomeMessage();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        tvTyping = findViewById(R.id.tvTyping);
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText("Trucker Assistant");
    }
    private void initFirebase() {
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
    }
    private void initIntentPatterns() {
        intentPatterns = new HashMap<>();
        // Booking intents
        intentPatterns.put("BOOK_TRUCK", Pattern.compile(
                ".*(book|booking|truck\\s*chahiye|gaadi\\s*book|transport|bhejo|send|deliver).*",
                Pattern.CASE_INSENSITIVE));
        // Track intents
        intentPatterns.put("TRACK_BOOKING", Pattern.compile(
                ".*(track|tracking|kahan\\s*hai|status|location|kidhar|where).*",
                Pattern.CASE_INSENSITIVE));
        // Price intents
        intentPatterns.put("CHECK_PRICE", Pattern.compile(
                ".*(price|rate|kitna|cost|charge|paisa|rupee|₹|amount|fare).*",
                Pattern.CASE_INSENSITIVE));
        // Help intents
        intentPatterns.put("HELP", Pattern.compile(
                ".*(help|madad|kaise|how|support|problem|issue|guide).*",
                Pattern.CASE_INSENSITIVE));
        // Greeting intents
        intentPatterns.put("GREETING", Pattern.compile(
                ".*(hi|hello|hey|namaste|namaskar|hlo|hii|good\\s*morning|good\\s*evening).*",
                Pattern.CASE_INSENSITIVE));
        // Cancel intents
        intentPatterns.put("CANCEL", Pattern.compile(
                ".*(cancel|band|nahi|no|ruko|stop|exit|quit|back).*",
                Pattern.CASE_INSENSITIVE));
        // Confirm intents
        intentPatterns.put("CONFIRM", Pattern.compile(
                ".*(yes|haan|ha|ok|okay|theek|confirm|done|sahi|sure|proceed).*",
                Pattern.CASE_INSENSITIVE));
        // Available trucks
        intentPatterns.put("AVAILABLE_TRUCKS", Pattern.compile(
                ".*(available|free|khali|trucks\\s*dikhao|list|show\\s*trucks|see\\s*trucks).*",
                Pattern.CASE_INSENSITIVE));
        // My bookings
        intentPatterns.put("MY_BOOKINGS", Pattern.compile(
                ".*(my\\s*booking|meri\\s*booking|booking\\s*list|orders|my\\s*orders).*",
                Pattern.CASE_INSENSITIVE));
        // Thank you
        intentPatterns.put("THANKS", Pattern.compile(
                ".*(thank|thanks|dhanyawad|shukriya|thnx|thx).*",
                Pattern.CASE_INSENSITIVE));
    }
    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSend.setOnClickListener(v -> sendMessage());
        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            sendMessage();
            return true;
        });
    }
    private void sendWelcomeMessage() {
        String userName = prefManager.getUserName();
        String welcome = "🙏 Namaste" + (userName != null ? " " + userName : "") + "!\n\n" +
                "Main aapka Trucker Assistant hoon. Main aapki kaise madad kar sakta hoon?\n\n" +
                "📦 Truck Book karna hai\n" +
                "🔍 Booking Track karna hai\n" +
                "💰 Rate check karna hai\n" +
                "🚚 Available Trucks dekhna hai\n" +
                "❓ Help chahiye\n\n" +
                "Bas type karo ya upar se select karo!";
        addBotMessage(welcome);
    }
    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) {
            return;
        }
        // Add user message
        addUserMessage(message);
        etMessage.setText("");
        // Show typing indicator
        showTyping(true);
        // Process message with delay for natural feel
        handler.postDelayed(() -> {
            processMessage(message);
            showTyping(false);
        }, 800);
    }
    private void processMessage(String userMessage) {
        String message = userMessage.toLowerCase().trim();
        // Handle based on current state
        if (currentState != ConversationState.IDLE) {
            handleStatefulConversation(message);
            return;
        }
        // Detect intent
        String intent = detectIntent(message);
        handleIntent(intent, message);
    }
    private String detectIntent(String message) {
        for (Map.Entry<String, Pattern> entry : intentPatterns.entrySet()) {
            if (entry.getValue().matcher(message).matches()) {
                return entry.getKey();
            }
        }
        return "UNKNOWN";
    }
    private void handleIntent(String intent, String message) {
        switch (intent) {
            case "GREETING":
                handleGreeting();
                break;
            case "BOOK_TRUCK":
                startBookingFlow();
                break;
            case "TRACK_BOOKING":
                startTrackingFlow();
                break;
            case "CHECK_PRICE":
                handlePriceCheck();
                break;
            case "AVAILABLE_TRUCKS":
                handleAvailableTrucks();
                break;
            case "MY_BOOKINGS":
                handleMyBookings();
                break;
            case "HELP":
                handleHelp();
                break;
            case "CANCEL":
                handleCancel();
                break;
            case "THANKS":
                handleThanks();
                break;
            default:
                handleUnknown();
                break;
        }
    }
    // ==================== INTENT HANDLERS ====================
    private void handleGreeting() {
        String[] responses = {
                "🙏 Namaste! Kaise madad kar sakta hoon?",
                "👋 Hello! Kya service chahiye aapko?",
                "🙏 Ji haan, batao kya karna hai?",
                "Hello! Truck booking ya tracking - kya karna hai?"
        };
        addBotMessage(responses[(int) (Math.random() * responses.length)] + "\n\n" +
                "• Truck Book karna hai\n" +
                "• Booking Track karna hai\n" +
                "• Rates check karna hai");
    }
    private void startBookingFlow() {
        currentState = ConversationState.BOOKING_PICKUP;
        sessionData.clear();
        String response = "🚚 Truck Booking shuru karte hain!\n\n" +
                "📍 Sabse pehle batao - **Pickup Location** kya hai?\n\n" +
                "(City ya full address batao, e.g., Delhi, Mumbai, Jaipur)";
        addBotMessage(response);
    }
    private void handleStatefulConversation(String message) {
        // Check for cancel
        if (intentPatterns.get("CANCEL").matcher(message).matches()) {
            handleCancel();
            return;
        }
        switch (currentState) {
            case BOOKING_PICKUP:
                sessionData.put("pickup", message);
                currentState = ConversationState.BOOKING_DROP;
                addBotMessage("✅ Pickup: " + capitalize(message) + "\n\n" +
                        "📍 Ab **Drop Location** batao - maal kahan pahunchana hai?");
                break;
            case BOOKING_DROP:
                sessionData.put("drop", message);
                currentState = ConversationState.BOOKING_DATE;
                addBotMessage("✅ Drop: " + capitalize(message) + "\n\n" +
                        "📅 **Pickup Date** kab chahiye?\n\n" +
                        "(e.g., Kal, Parso, 15 Feb, Aaj)");
                break;
            case BOOKING_DATE:
                sessionData.put("date", message);
                currentState = ConversationState.BOOKING_GOODS;
                addBotMessage("✅ Date: " + capitalize(message) + "\n\n" +
                        "📦 **Goods ki details** batao:\n\n" +
                        "• Kya bhejjna hai? (Electronics, Furniture, etc.)\n" +
                        "• Kitna weight hai? (e.g., 500 kg, 2 ton)");
                break;
            case BOOKING_GOODS:
                sessionData.put("goods", message);
                currentState = ConversationState.BOOKING_CONFIRM;
                showBookingSummary();
                break;
            case BOOKING_CONFIRM:
                if (intentPatterns.get("CONFIRM").matcher(message).matches()) {
                    confirmBooking();
                } else {
                    addBotMessage("❌ Booking cancel ki gayi.\n\n" +
                            "Kuch aur help chahiye? 'Book Truck' ya 'Help' type karo!");
                    resetState();
                }
                break;
            case TRACK_BOOKING:
                trackBooking(message);
                break;
            default:
                resetState();
                handleUnknown();
                break;
        }
    }
    private void showBookingSummary() {
        String summary = "📋 **Booking Summary:**\n\n" +
                "📍 Pickup: " + capitalize(sessionData.get("pickup")) + "\n" +
                "📍 Drop: " + capitalize(sessionData.get("drop")) + "\n" +
                "📅 Date: " + capitalize(sessionData.get("date")) + "\n" +
                "📦 Goods: " + capitalize(sessionData.get("goods")) + "\n\n" +
                "💰 Estimated Price: ₹2,500 - ₹5,000\n" +
                "(Final price distance pe depend karega)\n\n" +
                "✅ Confirm karna hai? (Haan / Nahi)";
        addBotMessage(summary);
    }
    private void confirmBooking() {
        addBotMessage("⏳ Booking create ho rahi hai...");
        // Create booking
        Booking booking = new Booking();
        booking.setBookingNumber(Booking.generateBookingNumber());
        booking.setConsumerId(prefManager.getUserId());
        booking.setConsumerName(prefManager.getUserName());
        booking.setConsumerPhone(prefManager.getUserPhone());
        booking.setPickupAddress(capitalize(sessionData.get("pickup")));
        booking.setDropAddress(capitalize(sessionData.get("drop")));
        booking.setPickupDate(sessionData.get("date"));
        booking.setGoodsType(sessionData.get("goods"));
        booking.setStatus(Constants.BOOKING_PENDING);
        booking.setPaymentStatus(Constants.PAYMENT_PENDING);
        booking.setTotalAmount(3500); // Placeholder
        booking.setCreatedAt(System.currentTimeMillis());
        firestoreHelper.saveBooking(booking, new FirestoreHelper.DataCallback<String>() {
            @Override
            public void onSuccess(String bookingId) {
                String response = "🎉 **Booking Successful!**\n\n" +
                        "📋 Booking ID: " + booking.getBookingNumber() + "\n\n" +
                        "✅ Aapki booking ho gayi hai!\n" +
                        "Jaldi hi ek vendor aapko contact karega.\n\n" +
                        "📍 Track karne ke liye:\n" +
                        "'Track " + booking.getBookingNumber() + "' type karo\n\n" +
                        "Kuch aur help chahiye?";
                addBotMessage(response);
                resetState();
            }
            @Override
            public void onError(String error) {
                addBotMessage("❌ Booking save nahi ho payi.\n\n" +
                        "Error: " + error + "\n\n" +
                        "Please dobara try karo ya 'Help' type karo.");
                resetState();
            }
        });
    }
    private void startTrackingFlow() {
        currentState = ConversationState.TRACK_BOOKING;
        addBotMessage("🔍 Booking track karne ke liye **Booking ID** batao\n\n" +
                "(e.g., BOOK-2024-00001)");
    }
    private void trackBooking(String bookingNumber) {
        addBotMessage("🔍 Booking dhundh raha hoon...");
        // Simulate tracking - in real app, fetch from Firebase
        handler.postDelayed(() -> {
            String response = "📦 **Booking Status**\n\n" +
                    "🆔 ID: " + bookingNumber.toUpperCase() + "\n\n" +
                    "📍 Status: 🚚 IN TRANSIT\n\n" +
                    "🚛 Truck: DL01AB1234\n" +
                    "👤 Driver: Ramesh Kumar\n" +
                    "📞 Contact: 98765-43210\n\n" +
                    "📍 Last Location: Highway, near Jaipur\n" +
                    "⏰ Expected Delivery: Today 6:00 PM\n\n" +
                    "Driver ko call karna hai? 📞";
            addBotMessage(response);
            resetState();
        }, 1000);
    }
    private void handlePriceCheck() {
        String response = "💰 **Transport Rates:**\n\n" +
                "🚛 **Mini Truck (1-2 Ton)**\n" +
                "   ₹15-20 per km\n\n" +
                "🚚 **Medium Truck (3-5 Ton)**\n" +
                "   ₹20-25 per km\n\n" +
                "🚛 **Large Truck (8-10 Ton)**\n" +
                "   ₹25-35 per km\n\n" +
                "🚛 **Trailer (15+ Ton)**\n" +
                "   ₹35-50 per km\n\n" +
                "📍 Exact rate distance aur goods pe depend karta hai.\n\n" +
                "Booking start karne ke liye 'Book Truck' type karo! 🚚";
        addBotMessage(response);
    }
    private void handleAvailableTrucks() {
        addBotMessage("🔍 Available trucks dhundh raha hoon...");
        firestoreHelper.getAvailableTrucks(new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                if (trucks.isEmpty()) {
                    addBotMessage("😔 Abhi koi truck available nahi hai.\n\n" +
                            "Thodi der mein try karo ya booking request karo!");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                sb.append("🚚 **Available Trucks:**\n\n");
                int count = 0;
                for (Truck truck : trucks) {
                    if (count >= 5) break;
                    count++;
                    sb.append(getNumberEmoji(count)).append(" **").append(truck.getTruckNumber()).append("**\n");
                    sb.append("   Type: ").append(getTruckTypeDisplay(truck.getTruckType())).append("\n");
                    sb.append("   Capacity: ").append(truck.getCapacityTons()).append(" Ton\n");
                    sb.append("   Rate: ₹").append(truck.getPricePerKm()).append("/km\n\n");
                }
                sb.append("Book karne ke liye 'Book Truck' type karo! 🚀");
                addBotMessage(sb.toString());
            }
            @Override
            public void onError(String error) {
                addBotMessage("❌ Trucks load nahi ho paye.\n\n" +
                        "Please dobara try karo!");
            }
        });
    }
    private void handleMyBookings() {
        String userId = prefManager.getUserId();
        if (userId == null) {
            addBotMessage("⚠️ Please pehle login karo bookings dekhne ke liye.");
            return;
        }
        addBotMessage("📋 Aapki bookings load ho rahi hain...");
        firestoreHelper.getBookingsByConsumer(userId, new FirestoreHelper.ListCallback<Booking>() {
            @Override
            public void onSuccess(List<Booking> bookings) {
                if (bookings.isEmpty()) {
                    addBotMessage("📭 Aapki koi booking nahi hai abhi.\n\n" +
                            "Nayi booking ke liye 'Book Truck' type karo! 🚚");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                sb.append("📋 **Your Bookings:**\n\n");
                int count = 0;
                for (Booking booking : bookings) {
                    if (count >= 5) break;
                    count++;
                    String statusEmoji = getStatusEmoji(booking.getStatus());
                    sb.append(getNumberEmoji(count)).append(" **").append(booking.getBookingNumber()).append("**\n");
                    sb.append("   📍 ").append(booking.getPickupAddress()).append(" → ").append(booking.getDropAddress()).append("\n");
                    sb.append("   ").append(statusEmoji).append(" ").append(booking.getStatus().toUpperCase()).append("\n\n");
                }
                sb.append("Track karne ke liye booking ID type karo!");
                addBotMessage(sb.toString());
            }
            @Override
            public void onError(String error) {
                addBotMessage("❌ Bookings load nahi ho payi.\n\n" +
                        "Please dobara try karo!");
            }
        });
    }
    private void handleHelp() {
        String response = "❓ **Help & Support**\n\n" +
                "Main in cheezon mein madad kar sakta hoon:\n\n" +
                "🚚 **'Book Truck'**\n" +
                "   Nayi booking karo\n\n" +
                "🔍 **'Track Booking'**\n" +
                "   Booking status dekho\n\n" +
                "💰 **'Rates'**\n" +
                "   Transport rates dekho\n\n" +
                "📋 **'My Bookings'**\n" +
                "   Apni bookings dekho\n\n" +
                "🚛 **'Available Trucks'**\n" +
                "   Free trucks dekho\n\n" +
                "━━━━━━━━━━━━━━━━━━━━\n" +
                "📞 **Customer Support:**\n" +
                "   1800-XXX-XXXX (Toll Free)\n\n" +
                "📧 **Email:**\n" +
                "   support@trucker.com\n\n" +
                "Kya help chahiye? Bas type karo! 😊";
        addBotMessage(response);
    }
    private void handleCancel() {
        resetState();
        addBotMessage("✅ Cancelled!\n\nKuch aur help chahiye? Type karo ya options mein se choose karo:\n\n" +
                "• Book Truck\n" +
                "• Track Booking\n" +
                "• My Bookings\n" +
                "• Help");
    }
    private void handleThanks() {
        String[] responses = {
                "🙏 Dhanyawad! Kuch aur madad chahiye?",
                "😊 Welcome! Aur kuch help?",
                "🙏 Thank you! Koi aur sawal?",
                "Happy to help! 😊 Aur kya kar sakta hoon?"
        };
        addBotMessage(responses[(int) (Math.random() * responses.length)]);
    }
    private void handleUnknown() {
        String response = "🤔 Samajh nahi aaya...\n\n" +
                "Yeh try karo:\n\n" +
                "• **'Book Truck'** - Booking ke liye\n" +
                "• **'Track'** - Status check ke liye\n" +
                "• **'Rates'** - Price ke liye\n" +
                "• **'Help'** - Madad ke liye\n\n" +
                "Ya simple Hindi/English mein batao kya chahiye! 😊";
        addBotMessage(response);
    }
    // ==================== HELPER METHODS ====================
    private void addUserMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, ChatMessage.TYPE_USER);
        messageList.add(chatMessage);
        adapter.notifyItemInserted(messageList.size() - 1);
        scrollToBottom();
    }
    private void addBotMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, ChatMessage.TYPE_BOT);
        messageList.add(chatMessage);
        adapter.notifyItemInserted(messageList.size() - 1);
        scrollToBottom();
    }
    private void scrollToBottom() {
        recyclerView.smoothScrollToPosition(messageList.size() - 1);
    }
    private void showTyping(boolean show) {
        tvTyping.setVisibility(show ? View.VISIBLE : View.GONE);
    }
    private void resetState() {
        currentState = ConversationState.IDLE;
        sessionData.clear();
    }
    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
    private String getStatusEmoji(String status) {
        if (status == null) return "📋";
        switch (status) {
            case Constants.BOOKING_PENDING: return "⏳";
            case Constants.BOOKING_CONFIRMED: return "✅";
            case Constants.BOOKING_IN_TRANSIT: return "🚚";
            case Constants.BOOKING_DELIVERED: return "📦";
            case Constants.BOOKING_CANCELLED: return "❌";
            default: return "📋";
        }
    }
    private String getTruckTypeDisplay(String type) {
        if (type == null) return "Unknown";
        switch (type) {
            case Constants.TRUCK_MINI: return "Mini (1-2T)";
            case Constants.TRUCK_MEDIUM: return "Medium (3-5T)";
            case Constants.TRUCK_LARGE: return "Large (8-10T)";
            case Constants.TRUCK_TRAILER: return "Trailer (15T+)";
            default: return type;
        }
    }
    private String getNumberEmoji(int num) {
        switch (num) {
            case 1: return "1️⃣";
            case 2: return "2️⃣";
            case 3: return "3️⃣";
            case 4: return "4️⃣";
            case 5: return "5️⃣";
            default: return "•";
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
