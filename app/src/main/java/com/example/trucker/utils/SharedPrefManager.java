package com.example.trucker.utils;
import android.content.Context;
import android.content.SharedPreferences;
import com.example.trucker.models.User;
import com.google.gson.Gson;
public class SharedPrefManager {
    private static final String PREF_NAME = "TruckerPrefs";
    private static final String KEY_USER = "user";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_FCM_TOKEN = "fcm_token";
    private static final String KEY_ROLE = "user_role";
    private static SharedPrefManager instance;
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private Gson gson;
    private SharedPrefManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
        gson = new Gson();
    }
    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context);
        }
        return instance;
    }
    // ==================== USER METHODS ====================
    // Save User
    public void saveUser(User user) {
        String userJson = gson.toJson(user);
        editor.putString(KEY_USER, userJson);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        if (user.getRole() != null) {
            editor.putString(KEY_ROLE, user.getRole());
        }
        editor.apply();
    }
    // Get User Object
    public User getUser() {
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }
    // Get User Name
    public String getUserName() {
        User user = getUser();
        return (user != null) ? user.getName() : "";
    }
    // Get User Phone
    public String getUserPhone() {
        User user = getUser();
        return (user != null) ? user.getPhone() : "";
    }
    // Get User ID
    public String getUserId() {
        User user = getUser();
        return (user != null) ? user.getUserId() : "";
    }
    // Get User Email
    public String getUserEmail() {
        User user = getUser();
        return (user != null) ? user.getEmail() : "";
    }
    // Get User Role
    public String getUserRole() {
        User user = getUser();
        if (user != null && user.getRole() != null) {
            return user.getRole();
        }
        return prefs.getString(KEY_ROLE, null);
    }
    // Get User Profile Image
    public String getUserProfileImage() {
        User user = getUser();
        return (user != null) ? user.getProfileImage() : "";
    }
    // ==================== LOGIN STATUS ====================
    // Check Login Status
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    // Set Login Status
    public void setLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }
    // ==================== FCM TOKEN ====================
    // Set FCM Token
    public void setFcmToken(String token) {
        editor.putString(KEY_FCM_TOKEN, token);
        editor.apply();
    }
    // Get FCM Token
    public String getFcmToken() {
        return prefs.getString(KEY_FCM_TOKEN, null);
    }
    // ==================== GENERIC METHODS ====================
    // Save String
    public void saveString(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }
    // Get String
    public String getString(String key, String defaultValue) {
        return prefs.getString(key, defaultValue);
    }
    // Save Boolean
    public void saveBoolean(String key, boolean value) {
        editor.putBoolean(key, value);
        editor.apply();
    }
    // Get Boolean
    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }
    // Save Int
    public void saveInt(String key, int value) {
        editor.putInt(key, value);
        editor.apply();
    }
    // Get Int
    public int getInt(String key, int defaultValue) {
        return prefs.getInt(key, defaultValue);
    }
    // Save Long
    public void saveLong(String key, long value) {
        editor.putLong(key, value);
        editor.apply();
    }
    // Get Long
    public long getLong(String key, long defaultValue) {
        return prefs.getLong(key, defaultValue);
    }
    // ==================== CLEAR/LOGOUT ====================
    // Logout
    public void logout() {
        editor.clear();
        editor.apply();
        instance = null;
    }
    // Clear All
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
    // Remove Specific Key
    public void remove(String key) {
        editor.remove(key);
        editor.apply();
    }
}
