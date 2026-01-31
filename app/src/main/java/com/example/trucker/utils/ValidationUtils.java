package com.example.trucker.utils;
import android.text.TextUtils;
import android.util.Patterns;
import java.util.regex.Pattern;
public class ValidationUtils {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern GST_PATTERN = Pattern.compile("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$");
    private static final Pattern TRUCK_PATTERN = Pattern.compile("^[A-Z]{2}[0-9]{1,2}[A-Z]{0,3}[0-9]{4}$");
    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    public static boolean isValidPhone(String phone) {
        if (TextUtils.isEmpty(phone)) return false;
        String clean = phone.replace(" ", "").replace("-", "");
        return PHONE_PATTERN.matcher(clean).matches();
    }
    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }
    public static boolean isValidName(String name) {
        return !TextUtils.isEmpty(name) && name.trim().length() >= 2;
    }
    public static boolean isValidGST(String gst) {
        if (TextUtils.isEmpty(gst)) return false;
        return GST_PATTERN.matcher(gst.toUpperCase().replace(" ", "")).matches();
    }
    public static boolean isValidTruckNumber(String truckNumber) {
        if (TextUtils.isEmpty(truckNumber)) return false;
        String clean = truckNumber.toUpperCase().replace(" ", "").replace("-", "");
        return TRUCK_PATTERN.matcher(clean).matches();
    }
    public static boolean isValidOTP(String otp) {
        return !TextUtils.isEmpty(otp) && otp.length() == 6 && TextUtils.isDigitsOnly(otp);
    }
    public static boolean isEmpty(String text) {
        return TextUtils.isEmpty(text) || text.trim().isEmpty();
    }
    public static boolean isValidAmount(String amount) {
        if (TextUtils.isEmpty(amount)) return false;
        try {
            return Double.parseDouble(amount) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    public static String formatPhone(String phone) {
        if (phone == null) return "";
        String clean = phone.replace(" ", "").replace("-", "");
        if (clean.startsWith("+91")) clean = clean.substring(3);
        else if (clean.startsWith("91") && clean.length() > 10) clean = clean.substring(2);
        return clean;
    }
    public static String formatTruckNumber(String truckNumber) {
        if (truckNumber == null) return "";
        return truckNumber.toUpperCase().replace(" ", "");
    }
    public static String formatAmount(double amount) {
        return String.format("₹%.2f", amount);
    }
}
