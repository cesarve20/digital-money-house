package com.digitalmoneyhouse.account_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cards")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false, unique = true, length = 16)
    private String number;

    @Column(name = "holder_name", nullable = false)
    private String holderName;

    @Column(name = "expiration_date", nullable = false, length = 5)
    private String expirationDate; // formato MM/YY

    @Column(nullable = false, length = 4)
    private String cvv;

    @Column(nullable = false)
    private String type; // DEBIT o CREDIT
}