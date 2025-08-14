package com.acme.fraud.alerts;

import com.acme.fraud.common.Dtos.Alert;
import com.acme.fraud.common.Dtos.RiskScore;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.Arrays;

@Component
public class AlertOrchestrator {

  private final KafkaTemplate<String, Object> kafka;

  public AlertOrchestrator(KafkaTemplate<String, Object> kafka) { this.kafka = kafka; }

  @KafkaListener(topics="risk.scores.v1", groupId="alerts")
  public void onScore(RiskScore r){
    Alert a = new Alert();
    a.alert_id = UUID.randomUUID().toString();
    a.event_id = r.event_id;
    a.score = r.score;
    double s = r.score;
    if (s >= 0.92) { a.action="BLOCK"; a.reasons = new String[]{"HIGH_SCORE"}; }
    else if (s >= 0.80) { a.action="STEP_UP"; a.reasons = new String[]{"REVIEW_SCORE"}; }
    else { a.action="ALLOW"; a.reasons = new String[]{"LOW_SCORE"}; }
    a.sla_ms = a.action.equals("BLOCK") ? 1000 : (a.action.equals("STEP_UP") ? 5000 : 0);
    kafka.send("alerts.v1", r.account_id, a);
  }
}