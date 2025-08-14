package com.acme.fraud.caseapi;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Arrays;

@Entity @Table(name="alerts")
public class AlertEntity {
  @Id
  public String alertId;
  public String eventId;
  public String action;
  public double score;
  public long slaMs;
  public Instant createdAt = Instant.now();
  @Lob
  public String reasons; // comma-separated
}