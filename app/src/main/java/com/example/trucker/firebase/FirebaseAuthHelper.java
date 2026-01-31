package com.example.trucker.firebase;
import android.app.Activity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.auth.AuthResult;
import java.util.concurrent.TimeUnit;
public class FirebaseAuthHelper {
    private static FirebaseAuthHelper instance;
    private FirebaseAuth auth;
    private String verificationId;
    private FirebaseAuthHelper() {
        auth = FirebaseAuth.getInstance();
    }
    public static synchronized FirebaseAuthHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseAuthHelper();
        }
        return instance;
    }
    // ==================== CALLBACKS ====================
    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(String error);
    }
    public interface OTPCallback {
        void onCodeSent(String verificationId);
        void onVerificationCompleted(PhoneAuthCredential credential);
        void onVerificationFailed(String error);
    }
    // ==================== GETTERS ====================
    public FirebaseAuth getAuth() {
        return auth;
    }
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }
    public String getVerificationId() {
        return verificationId;
    }
    // ==================== OTP AUTHENTICATION ====================
    public void sendOTP(Activity activity, String phoneNumber, OTPCallback callback) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(PhoneAuthCredential credential) {
                        callback.onVerificationCompleted(credential);
                    }
                    @Override
                    public void onVerificationFailed(com.google.firebase.FirebaseException e) {
                        callback.onVerificationFailed(e.getMessage());
                    }
                    @Override
                    public void onCodeSent(String vId, PhoneAuthProvider.ForceResendingToken token) {
                        verificationId = vId;
                        callback.onCodeSent(vId);
                    }
                })
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }
    public void verifyOTP(String otp, AuthCallback callback) {
        if (verificationId == null) {
            callback.onFailure("Verification ID is null. Please request OTP again.");
            return;
        }
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        signInWithCredential(credential, callback);
    }
    public void signInWithCredential(PhoneAuthCredential credential, AuthCallback callback) {
        auth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
    // ==================== EMAIL AUTHENTICATION ====================
    public void signInWithEmail(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
    public void signUpWithEmail(String email, String password, AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
    public void resetPassword(String email, AuthCallback callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
    // ==================== SIGN OUT ====================
    public void signOut() {
        auth.signOut();
    }
    // ==================== HELPER METHODS ====================
    public void updateEmail(String newEmail, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            user.updateEmail(newEmail)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                    .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
        } else {
            callback.onFailure("No user logged in");
        }
    }
    public void updatePassword(String newPassword, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            user.updatePassword(newPassword)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                    .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
        } else {
            callback.onFailure("No user logged in");
        }
    }
    public void deleteAccount(AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            user.delete()
                    .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                    .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
        } else {
            callback.onFailure("No user logged in");
        }
    }
    public void sendEmailVerification(AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            user.sendEmailVerification()
                    .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                    .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
        } else {
            callback.onFailure("No user logged in");
        }
    }
    public boolean isEmailVerified() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && user.isEmailVerified();
    }
}
