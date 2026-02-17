package com.test.mini.payments.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payments")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder(builderMethodName = "of")
@ToString
public class Payment {
    @Id
    private String id;
    @Column(name = "order_id", nullable = false)
    private String orderId;
    @Column(name = "amount",nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING) // Explicitly specifies STRING type
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

}
