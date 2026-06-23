package com.returns.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String orderId;
    
    private String productName;
    private String productSku;
    private BigDecimal price;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String refundPolicy;
    
    @Column(columnDefinition = "TEXT")
    private String description;
}