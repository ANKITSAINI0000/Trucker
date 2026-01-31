package com.example.trucker.firebase;
import com.example.trucker.models.Booking;
import com.example.trucker.models.Truck;
import com.example.trucker.models.User;
import com.example.trucker.models.Bilty;
import com.example.trucker.utils.Constants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;
public class FirestoreHelper {
    private static FirestoreHelper instance;
    private FirebaseFirestore db;

    private FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirestoreHelper getInstance() {
        if (instance == null) {
            instance =FirestoreHelper.getInstance();
        }
        return instance;
    }

    // ==================== CALLBACKS ====================
    public interface DataCallback<T> {
        void onSuccess(T data);

        void onFailure(String error);
    }

    public interface ListCallback<T> {
        void onSuccess(List<T> list);

        void onFailure(String error);
    }

    // ==================== USER METHODS ====================
    public void saveUser(User user, DataCallback<Boolean> callback) {
        String id = user.getUserId() != null ? user.getUserId() : db.collection(Constants.COLLECTION_USERS).document().getId();
        user.setUserId(id);
        db.collection(Constants.COLLECTION_USERS)
                .document(id)
                .set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getUser(String userId, DataCallback<User> callback) {
        db.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        User user = doc.toObject(User.class);
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure("User not found");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getUsersByRole(String role, ListCallback<User> callback) {
        db.collection(Constants.COLLECTION_USERS)
                .whereEqualTo("role", role)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<User> users = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            users.add(user);
                        }
                    }
                    callback.onSuccess(users);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void updateUserStatus(String userId, String status, DataCallback<Boolean> callback) {
        db.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .update("status", status)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void updateUser(User user, DataCallback<Boolean> callback) {
        db.collection(Constants.COLLECTION_USERS)
                .document(user.getUserId())
                .set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // ==================== TRUCK METHODS ====================
    public void saveTruck(Truck truck, DataCallback<Boolean> callback) {
        String id = truck.getId() != null ? truck.getId() : db.collection(Constants.COLLECTION_TRUCKS).document().getId();
        truck.setId(id);
        db.collection(Constants.COLLECTION_TRUCKS)
                .document(id)
                .set(truck)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getAllTrucks(ListCallback<Truck> callback) {
        db.collection(Constants.COLLECTION_TRUCKS)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Truck> trucks = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Truck truck = doc.toObject(Truck.class);
                        if (truck != null) {
                            trucks.add(truck);
                        }
                    }
                    callback.onSuccess(trucks);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getAvailableTrucks(ListCallback<Truck> callback) {
        db.collection(Constants.COLLECTION_TRUCKS)
                .whereEqualTo("status", Constants.TRUCK_AVAILABLE)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Truck> trucks = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Truck truck = doc.toObject(Truck.class);
                        if (truck != null) {
                            trucks.add(truck);
                        }
                    }
                    callback.onSuccess(trucks);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getTrucksByVendor(String vendorId, ListCallback<Truck> callback) {
        db.collection(Constants.COLLECTION_TRUCKS)
                .whereEqualTo("vendorId", vendorId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Truck> trucks = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Truck truck = doc.toObject(Truck.class);
                        if (truck != null) {
                            trucks.add(truck);
                        }
                    }
                    callback.onSuccess(trucks);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void updateTruckStatus(String truckId, String status, DataCallback<Boolean> callback) {
        db.collection(Constants.COLLECTION_TRUCKS)
                .document(truckId)
                .update("status", status)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void deleteTruck(String truckId, DataCallback<Boolean> callback) {
        db.collection(Constants.COLLECTION_TRUCKS)
                .document(truckId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // ==================== BOOKING METHODS ====================
    public void saveBooking(Booking booking, DataCallback<Boolean> callback) {
        String id = booking.getId() != null ? booking.getId() : db.collection(Constants.COLLECTION_BOOKINGS).document().getId();
        booking.setId(id);
        db.collection(Constants.COLLECTION_BOOKINGS)
                .document(id)
                .set(booking)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getBookingsByConsumer(String consumerId, ListCallback<Booking> callback) {
        db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("consumerId", consumerId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Booking> bookings = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Booking booking = doc.toObject(Booking.class);
                        if (booking != null) {
                            bookings.add(booking);
                        }
                    }
                    callback.onSuccess(bookings);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getBookingsByVendor(String vendorId, ListCallback<Booking> callback) {
        db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("vendorId", vendorId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Booking> bookings = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Booking booking = doc.toObject(Booking.class);
                        if (booking != null) {
                            bookings.add(booking);
                        }
                    }
                    callback.onSuccess(bookings);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getAllBookings(ListCallback<Booking> callback) {
        db.collection(Constants.COLLECTION_BOOKINGS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Booking> bookings = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Booking booking = doc.toObject(Booking.class);
                        if (booking != null) {
                            bookings.add(booking);
                        }
                    }
                    callback.onSuccess(bookings);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void updateBookingStatus(String bookingId, String status, DataCallback<Boolean> callback) {
        db.collection(Constants.COLLECTION_BOOKINGS)
                .document(bookingId)
                .update("status", status)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // ==================== BILTY METHODS ====================
    public void getAllBilties(ListCallback<Bilty> callback) {
        db.collection(Constants.COLLECTION_BILTY)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Bilty> bilties = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Bilty bilty = doc.toObject(Bilty.class);
                        if (bilty != null) {
                            bilties.add(bilty);
                        }
                    }
                    callback.onSuccess(bilties);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
}