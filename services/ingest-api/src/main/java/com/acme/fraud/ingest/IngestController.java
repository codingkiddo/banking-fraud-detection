package com.acme.fraud.ingest;

import com.acme.fraud.common.Dtos.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
public class IngestController {

  private final KafkaTemplate<String, Object> kafka;

  @PostMapping("/transactions")
  public ResponseEntity<?> publish(@RequestBody @Validated Transaction txn) {
    kafka.send("txn.raw.v1", txn.account_id, txn);
    return ResponseEntity.accepted().build();
  }
}