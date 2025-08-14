package com.acme.fraud.gateway;

import com.acme.fraud.common.Dtos.Transaction;
import com.acme.fraud.common.Dtos.EnrichedTxn;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class StreamGateway {

  private final KafkaTemplate<String, Object> kafka;
  private final RestTemplate restTemplate = new RestTemplate();

  @Value("${FEATURE_SERVICE_URL:http://localhost:8082}")
  private String featureUrl;

  @KafkaListener(topics="txn.raw.v1", groupId="enricher")
  public void onTxn(Transaction t) {
    @SuppressWarnings("unchecked")
    Map<String,Object> features = restTemplate.postForObject(featureUrl + "/compute", t, Map.class);
    EnrichedTxn et = new EnrichedTxn();
    et.event_id = t.event_id;
    et.account_id = t.account_id;
    et.features = features != null ? features : new HashMap<>();
    kafka.send("txn.enriched.v1", t.account_id, et);
  }
}