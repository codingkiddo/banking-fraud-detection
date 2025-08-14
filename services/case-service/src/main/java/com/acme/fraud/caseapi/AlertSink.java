package com.acme.fraud.caseapi;

import com.acme.fraud.common.Dtos.Alert;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AlertSink {

  private final AlertRepo repo;
  public AlertSink(AlertRepo repo){ this.repo = repo; }

  @KafkaListener(topics="alerts.v1", groupId="case")
  public void onAlert(Alert a){
    AlertEntity e = new AlertEntity();
    e.alertId = a.alert_id;
    e.eventId = a.event_id;
    e.action = a.action;
    e.score = a.score;
    e.slaMs = a.sla_ms;
    e.reasons = String.join(",", a.reasons!=null ? a.reasons : new String[]{});
    repo.save(e);
  }
}