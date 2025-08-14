package com.acme.fraud.features;

import com.acme.fraud.common.Dtos.Transaction;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
public class FeatureController {

  @PostMapping("/compute")
  public Map<String,Object> compute(@RequestBody Transaction t){
    Map<String,Object> f = new HashMap<>();
    double amt = t.amount;
    f.put("amt_z", (amt - 2000.0)/500.0);             // naive z-score
    f.put("mcc_risk", "4829".equals(t.mcc) ? 0.85 : 0.2);
    f.put("ip_dist_km", 0.0);                         // stub
    f.put("device_velocity_1h", 0.0);                 // stub
    f.put("acct_velocity_24h", 0.0);                  // stub
    f.put("customer_segment", "RETAIL");
    f.put("new_device_flag", t.device_id!=null && t.device_id.startsWith("NEW") ? 1 : 0);
    return f;
  }
}