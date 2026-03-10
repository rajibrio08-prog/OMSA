package com.example.webapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Item Purchase Details ---
    
    @Column(name = "order_id", nullable = false, length = 100)
    private String orderId;

    @Column(name = "order_name", nullable = false, length = 255)
    private String orderName;

    @Column(name = "purchase_invoice_number", length = 100)
    private String purchaseInvoiceNumber;

    @Column(name = "invoice_date")
    private LocalDate invoiceDate;

    @Column(name = "receive_date")
    private LocalDate receiveDate;
    
    @Column(name = "order_place_date")
    private LocalDate orderPlaceDate; // 🔥 নতুন ফিল্ড

    // আর্থিক ফিল্ড
    @Column(name = "purchase_amount", precision = 38, scale = 2)
    private BigDecimal purchaseAmount;

    @Column(name = "purchase_igst_amount", precision = 38, scale = 2)
    private BigDecimal purchaseIgstAmount;

    @Column(name = "total_purchase_amount", precision = 38, scale = 2)
    private BigDecimal totalPurchaseAmount; 
    
    @Column(name = "hsn_code", length = 50)
    private String hsnCode;
    
    @Column(name = "units", length = 50) 
    private String units; 

    // --- Order Shipping/Selling Details ---
    
    @Column(name = "selling_invoice_number", length = 100)
    private String sellingInvoiceNumber;

    @Column(name = "shipment_date")
    private LocalDate shipmentDate;

    @Column(name = "shipment_invoice_number", length = 100)
    private String shipmentInvoiceNumber;
    
    @Column(name = "selling_date")
    private LocalDate sellingDate;

    @Column(name = "selling_amount", precision = 38, scale = 2)
    private BigDecimal sellingAmount;

    @Column(name = "selling_igst_amount", precision = 38, scale = 2)
    private BigDecimal sellingIgstAmount;

    @Column(name = "total_selling_amount", precision = 38, scale = 2)
    private BigDecimal totalSellingAmount; 
    
    // --- Constructors ---
    public Item() {
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getOrderName() { return orderName; }
    public void setOrderName(String orderName) { this.orderName = orderName; }

    public String getPurchaseInvoiceNumber() { return purchaseInvoiceNumber; }
    public void setPurchaseInvoiceNumber(String purchaseInvoiceNumber) { this.purchaseInvoiceNumber = purchaseInvoiceNumber; }

    public LocalDate getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDate invoiceDate) { this.invoiceDate = invoiceDate; }

    public LocalDate getReceiveDate() { return receiveDate; }
    public void setReceiveDate(LocalDate receiveDate) { this.receiveDate = receiveDate; }

    public LocalDate getOrderPlaceDate() { return orderPlaceDate; } // 🔥
    public void setOrderPlaceDate(LocalDate orderPlaceDate) { this.orderPlaceDate = orderPlaceDate; } // 🔥

    public BigDecimal getPurchaseAmount() { return purchaseAmount; }
    public void setPurchaseAmount(BigDecimal purchaseAmount) { this.purchaseAmount = purchaseAmount; }
    
    public BigDecimal getPurchaseIgstAmount() { return purchaseIgstAmount; }
    public void setPurchaseIgstAmount(BigDecimal purchaseIgstAmount) { this.purchaseIgstAmount = purchaseIgstAmount; }

    public BigDecimal getTotalPurchaseAmount() { return totalPurchaseAmount; }
    public void setTotalPurchaseAmount(BigDecimal totalPurchaseAmount) { this.totalPurchaseAmount = totalPurchaseAmount; }

    public String getHsnCode() { return hsnCode; }
    public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }

    public String getUnits() { return units; }
    public void setUnits(String units) { this.units = units; }

    public String getSellingInvoiceNumber() { return sellingInvoiceNumber; }
    public void setSellingInvoiceNumber(String sellingInvoiceNumber) { this.sellingInvoiceNumber = sellingInvoiceNumber; }

    public LocalDate getShipmentDate() { return shipmentDate; }
    public void setShipmentDate(LocalDate shipmentDate) { this.shipmentDate = shipmentDate; }

    public String getShipmentInvoiceNumber() { return shipmentInvoiceNumber; }
    public void setShipmentInvoiceNumber(String shipmentInvoiceNumber) { this.shipmentInvoiceNumber = shipmentInvoiceNumber; }
    
    public LocalDate getSellingDate() { return sellingDate; }
    public void setSellingDate(LocalDate sellingDate) { this.sellingDate = sellingDate; }
    
    public BigDecimal getSellingAmount() { return sellingAmount; }
    public void setSellingAmount(BigDecimal sellingAmount) { this.sellingAmount = sellingAmount; }
    
    public BigDecimal getSellingIgstAmount() { return sellingIgstAmount; }
    public void setSellingIgstAmount(BigDecimal sellingIgstAmount) { this.sellingIgstAmount = sellingIgstAmount; }

    public BigDecimal getTotalSellingAmount() { return totalSellingAmount; }
    public void setTotalSellingAmount(BigDecimal totalSellingAmount) { this.totalSellingAmount = totalSellingAmount; }
}
