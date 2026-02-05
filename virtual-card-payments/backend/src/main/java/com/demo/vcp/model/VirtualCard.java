package com.demo.vcp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "virtual_cards")
public class VirtualCard {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "user_id")
  private User user;

  @Column(name = "card_token", nullable = false, unique = true, length = 64)
  private String cardToken;

  @Column(name = "last4", nullable = false, length = 4)
  private String last4;

  @Column(name = "expiry_month", nullable = false)
  private Integer expiryMonth;

  @Column(name = "expiry_year", nullable = false)
  private Integer expiryYear;

  @Column(nullable = false)
  private String status; // ACTIVE, FROZEN, CLOSED

  @Column(name = "limit_daily", nullable = false)
  private BigDecimal limitDaily;

  @Column(name = "limit_monthly", nullable = false)
  private BigDecimal limitMonthly;

  @Column(name = "merchant_lock")
  private String merchantLock;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();
}
