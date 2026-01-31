package com.example.trucker.models;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;
public class Truck {
    @DocumentId
    private String id ;
    private String truckId;
    private String vendorId;
    private String vendorName;
    private String truckNumber;
    private String truckType;
    private double capacityTons;
    private double pricePerKm;
    private String status;
    private String currentLocation;
    private String description;
    private String imageUrl;
    private boolean isAvailable;
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;
    // Empty constructor for Firebase
    public Truck() {}
    // Basic constructor
    public Truck(String vendorId, String truckNumber, String truckType, double capacityTons) {
        this.vendorId = vendorId;
        this.truckNumber = truckNumber;
        this.truckType = truckType;
        this.capacityTons = capacityTons;
        this.status = "available";
        this.isAvailable = true;
        this.pricePerKm = 15.0;
    }
    // ==================== GETTERS ====================
    public String getId() {
        return id;
    }
    public String getTruckId() {
        return truckId != null ? truckId : id;
    }
    public String getVendorId() {
        return vendorId;
    }
    public String getVendorName() {
        return vendorName;
    }
    public String getTruckNumber() {
        return truckNumber;
    }
    public String getTruckType() {
        return truckType;
    }
    public double getCapacityTons() {
        return capacityTons;
    }
    public double getPricePerKm() {
        return pricePerKm;
    }
    public String getStatus() {
        return status;
    }
    public String getCurrentLocation() {
        return currentLocation;
    }
    public String getDescription() {
        return description;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public boolean isAvailable() {
        return isAvailable;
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
    public void setTruckId(String truckId) {
        this.truckId = truckId;
    }
    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }
    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }
    public void setTruckNumber(String truckNumber) {
        this.truckNumber = truckNumber;
    }
    public void setTruckType(String truckType) {
        this.truckType = truckType;
    }
    public void setCapacityTons(double capacityTons) {
        this.capacityTons = capacityTons;
    }
    public void setPricePerKm(double pricePerKm) {
        this.pricePerKm = pricePerKm;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    // ==================== HELPER METHODS ====================
    public String getDisplayName() {
        return truckNumber + " (" + truckType + ")";
    }
}
