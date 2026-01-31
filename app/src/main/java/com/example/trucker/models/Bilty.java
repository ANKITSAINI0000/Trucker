package com.example.trucker.models;
import com.google.firebase.firestore.DocumentId;
import java.io.Serializable;
public class Bilty implements Serializable {
    @DocumentId
    private String id;  // ✅ ADDED
    private String biltyId;
    private String biltyNumber;
    private String bookingId;
    private String vendorId;
    private String consumerId;
    private String truckId;
    private String fromCity;
    private String toCity;
    private String fromAddress;
    private String toAddress;
    private String senderName;
    private String senderPhone;
    private String receiverName;
    private String receiverPhone;
    private String goodsDescription;
    private String goodsWeight;
    private String goodsQuantity;
    private double totalAmount;
    private double advanceAmount;
    private double balanceAmount;
    private String paymentMode;
    private String paymentStatus;
    private String status;
    private long createdAt;
    private long updatedAt;
    public Bilty() {}
    // ==================== ID METHODS (ADDED) ====================
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    // ==================== EXISTING GETTERS & SETTERS ====================
    public String getBiltyId() { return biltyId; }
    public void setBiltyId(String biltyId) { this.biltyId = biltyId; }
    public String getBiltyNumber() { return biltyNumber; }
    public void setBiltyNumber(String biltyNumber) { this.biltyNumber = biltyNumber; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }
    public String getConsumerId() { return consumerId; }
    public void setConsumerId(String consumerId) { this.consumerId = consumerId; }
    public String getTruckId() { return truckId; }
    public void setTruckId(String truckId) { this.truckId = truckId; }
    public String getFromCity() { return fromCity; }
    public void setFromCity(String fromCity) { this.fromCity = fromCity; }
    public String getToCity() { return toCity; }
    public void setToCity(String toCity) { this.toCity = toCity; }
    public String getFromAddress() { return fromAddress; }
    public void setFromAddress(String fromAddress) { this.fromAddress = fromAddress; }
    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getSenderPhone() { return senderPhone; }
    public void setSenderPhone(String senderPhone) { this.senderPhone = senderPhone; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }
    public String getGoodsDescription() { return goodsDescription; }
    public void setGoodsDescription(String goodsDescription) { this.goodsDescription = goodsDescription; }
    public String getGoodsWeight() { return goodsWeight; }
    public void setGoodsWeight(String goodsWeight) { this.goodsWeight = goodsWeight; }
    public String getGoodsQuantity() { return goodsQuantity; }
    public void setGoodsQuantity(String goodsQuantity) { this.goodsQuantity = goodsQuantity; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public double getAdvanceAmount() { return advanceAmount; }
    public void setAdvanceAmount(double advanceAmount) { this.advanceAmount = advanceAmount; }
    public double getBalanceAmount() { return balanceAmount; }
    public void setBalanceAmount(double balanceAmount) { this.balanceAmount = balanceAmount; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
    // ==================== HELPER METHODS ====================
    public static String generateBiltyNumber() {
        return "BLT" + System.currentTimeMillis();
    }
}
