package com.returns.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "return_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReturnRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String returnId;
    
    private String orderId;
    private String reason;
    private String condition;
    private String comments;
    
    @Enumerated(EnumType.STRING)
    private ReturnStatus status;
    
    private BigDecimal refundAmount;
    private LocalDate returnDeadline;
    private String returnAddress;
    private String trackingNumber;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private LocalDate receivedDate;
    private LocalDate refundDate;
    private String refundTransaction;
}