package com.example.pms_java.Applications.Monitor;

import com.example.pms_java.Infrastructures.Database.Drizzle;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/monitor")
public class MonitorController {
    private final Map<String, Drizzle> probes;

    public MonitorController(Map<String, Drizzle> probes) {
        this.probes = probes;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, String> checks = new LinkedHashMap<>();
        for (Map.Entry<String, Drizzle> probe : probes.entrySet()) {
            checks.put(probe.getKey(), probe.getValue().checkConnection() ? "ok" : "error");
        }
        boolean healthy = checks.values().stream().allMatch("ok"::equals);
        Map<String, Object> body = Map.of("status", healthy ? "ok" : "error", "checks", checks);
        return ResponseEntity.status(healthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
