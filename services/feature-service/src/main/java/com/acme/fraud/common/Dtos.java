package com.acme.fraud.common;

import java.time.Instant;
import java.util.Map;

public class Dtos {
  public static class Transaction {
    public String event_id;
    public Instant occurred_at;
    public String account_id;
    public String customer_id;
    public double amount;
    public String currency;
    public String channel;
    public String merchant_id;
    public String mcc;
    public String device_id;
    public String ip;
    public Double geo_lat;
    public Double geo_lon;
    public String status;
  }

  public static class EnrichedTxn {
    public String event_id;
    public String account_id;
    public Map<String,Object> features;
  }

  public static class RiskScore {
    public String event_id;
    public String account_id;
    public String model_version;
    public double score;
    public String[] reason_codes;
    public Map<String,Object> features;
  }

  public static class Alert {
    public String alert_id;
    public String event_id;
    public String action; // ALLOW | STEP_UP | BLOCK
    public String[] reasons;
    public double score;
    public long sla_ms;
  }
}