package com.example.trucker.models;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;
public class User {
    @DocumentId
    private String id;
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String role;
    private String status;
    private String profileImage;
    private String companyName;
    private String gstNumber;
    private String panNumber;
    private String address;
    private String fcmToken;
    private boolean isVerified;
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;
    // Empty constructor for Firebase
    public User() {}
    // Constructor with basic fields
    public User(String name, String phone, String role) {
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.status = "active";
        this.isVerified = false;
    }
    // Full constructor
    public User(String userId, String name, String email, String phone, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.status = "active";
        this.isVerified = false;
    }
    // ==================== GETTERS ====================
    public String getId() {
        return id;
    }
    public String getUserId() {
        return userId != null ? userId : id;
    }
    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
    public String getPhone() {
        return phone;
    }
    public String getRole() {
        return role;
    }
    public String getStatus() {
        return status;
    }
    public String getProfileImage() {
        return profileImage;
    }
    public String getCompanyName() {
        return companyName;
    }
    public String getGstNumber() {
        return gstNumber;
    }
    public String getPanNumber() {
        return panNumber;
    }
    public String getAddress() {
        return address;
    }
    public String getFcmToken() {
        return fcmToken;
    }
    public boolean isVerified() {
        return isVerified;
    }
    public Date getCreatedAt() {
        return createdAt;
    }
    public Date getUpdatedAt() {
        return updatedAt;
    }
    // ==================== SETTERS ====================
    public void setId(String id) {
        this.id = id;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public void setRole(String role) {
        this.role = role;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    public void setGstNumber(String gstNumber) {
        this.gstNumber = gstNumber;
    }
    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }
    public void setVerified(boolean verified) {
        isVerified = verified;
    }
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
