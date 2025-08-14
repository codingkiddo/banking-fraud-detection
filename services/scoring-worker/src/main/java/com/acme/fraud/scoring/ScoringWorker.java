package com.acme.fraud.scoring;

import com.acme.fraud.common.Dtos.EnrichedTxn;
import com.acme.fraud.common.Dtos.RiskScore;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class ScoringWorker {

  private final KafkaTemplate<String, Object> kafka;
  private final RestTemplate rt = new RestTemplate();

  @Value("${SCORING_URL:http://localhost:8501/score}")
  private String scoringUrl;

  @KafkaListener(topics="txn.enriched.v1", groupId="scoring")
  public void onEnriched(EnrichedTxn et){
    RiskScore rs = rt.postForObject(scoringUrl, et, RiskScore.class);
    if (rs != null) {
      kafka.send("risk.scores.v1", et.account_id, rs);
    }
  }
}