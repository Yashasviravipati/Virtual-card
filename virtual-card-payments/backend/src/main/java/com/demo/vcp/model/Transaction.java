package com.demo.vcp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "transactions")
public class Transaction {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false) @JoinColumn(name = "user_id")
  private User user;

  @ManyToOne(optional = false) @JoinColumn(name = "card_id")
  private VirtualCard card;

  @ManyToOne(optional = false) @JoinColumn(name = "merchant_id")
  private Merchant merchant;

  @Column(nullable = false)
  private String type; // AUTH, CAPTURE, REFUND

  @Column(nullable = false)
  private BigDecimal amount;

  @Column(nullable = false)
  private String currency = "USD";

  @Column(nullable = false)
  private String status; // APPROVED, DECLINED

  @Column(name = "decline_reason")
  private String declineReason;

  @Column(name = "correlation_id")
  private String correlationId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();
}
