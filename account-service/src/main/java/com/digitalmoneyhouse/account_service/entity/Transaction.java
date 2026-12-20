package com.digitalmoneyhouse.account_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String type; // INGRESO, EGRESO, TRANSFERENCIA

    @Column(nullable = false)
    private String description;

    private String origin;

    private String destination;

    @Column(nullable = false)
    private LocalDateTime dated;

    @PrePersist
    protected void onCreate() {
        if (this.dated == null) {
            this.dated = LocalDateTime.now();
        }
    }
}