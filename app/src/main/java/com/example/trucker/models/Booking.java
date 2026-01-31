package com.example.trucker.models;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;
import java.util.UUID;
public class Booking {
    @DocumentId
    private String id;
    private String bookingId;
    private String bookingNumber;
    private String consumerId;
    private String consumerName;
    private String consumerPhone;
    private String vendorId;
    private String vendorName;
    private String truckId;
    private String truckNumber;
    private String pickupAddress;
    private String dropAddress;
    private long pickupDate;
    private long bookingDate;
    private String goodsType;
    private String goodsWeight;
    private String goodsDescription;
    private String remarks;
    private double distanceKm;
    private double totalAmount;
    private String status;
    private String paymentStatus;
    private String biltyId;
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;
    // Empty constructor for Firebase
    public Booking() {}
    // Basic constructor
    public Booking(String consumerId, String vendorId, String truckId) {
        this.consumerId = consumerId;
        this.vendorId = vendorId;
        this.truckId = truckId;
        this.status = "pending";
        this.paymentStatus = "pending";
        this.bookingNumber = generateBookingNumber();
    }
    // ==================== STATIC METHODS ====================
    public static String generateBookingNumber() {
        return "BK" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
    // ==================== GETTERS ====================
    public String getId() {
        return id;
    }
    public String getBookingId() {
        return bookingId != null ? bookingId : id;
    }
    public String getBookingNumber() {
        return bookingNumber;
    }
    public String getConsumerId() {
        return consumerId;
    }
    public String getConsumerName() {
        return consumerName;
    }
    public String getConsumerPhone() {
        return consumerPhone;
    }
    public String getVendorId() {
        return vendorId;
    }
    public String getVendorName() {
        return vendorName;
    }
    public String getTruckId() {
        return truckId;
    }
    public String getTruckNumber() {
        return truckNumber;
    }
    public String getPickupAddress() {
        return pickupAddress;
    }
    public String getDropAddress() {
        return dropAddress;
    }
    public long getPickupDate() {
        return pickupDate;
    }
    public long getBookingDate() {
        return bookingDate;
    }
    public String getGoodsType() {
        return goodsType;
    }
    public String getGoodsWeight() {
        return goodsWeight;
    }
    public String getGoodsDescription() {
        return goodsDescription;
    }
    public String getRemarks() {
        return remarks;
    }
    public double getDistanceKm() {
        return distanceKm;
    }
    public double getTotalAmount() {
        return totalAmount;
    }
    public String getStatus() {
        return status;
    }
    public String getPaymentStatus() {
        return paymentStatus;
    }
    public String getBiltyId() {
        return biltyId;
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
    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }
    public void setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
    }
    public void setConsumerId(String consumerId) {
        this.consumerId = consumerId;
    }
    public void setConsumerName(String consumerName) {
        this.consumerName = consumerName;
    }
    public void setConsumerPhone(String consumerPhone) {
        this.consumerPhone = consumerPhone;
    }
    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }
    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }
    public void setTruckId(String truckId) {
        this.truckId = truckId;
    }
    public void setTruckNumber(String truckNumber) {
        this.truckNumber = truckNumber;
    }
    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }
    public void setDropAddress(String dropAddress) {
        this.dropAddress = dropAddress;
    }
    public void setPickupDate(long pickupDate) {
        this.pickupDate = pickupDate;
    }
    public void setBookingDate(long bookingDate) {
        this.bookingDate = bookingDate;
    }
    public void setGoodsType(String goodsType) {
        this.goodsType = goodsType;
    }
    public void setGoodsWeight(String goodsWeight) {
        this.goodsWeight = goodsWeight;
    }
    public void setGoodsDescription(String goodsDescription) {
        this.goodsDescription = goodsDescription;
    }
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    public void setBiltyId(String biltyId) {
        this.biltyId = biltyId;
    }
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
