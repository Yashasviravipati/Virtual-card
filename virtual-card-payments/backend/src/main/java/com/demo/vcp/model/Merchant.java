package com.demo.vcp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "merchants")
public class Merchant {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String mcc;

  @Column(name = "risk_score", nullable = false)
  private Integer riskScore = 0;
}
