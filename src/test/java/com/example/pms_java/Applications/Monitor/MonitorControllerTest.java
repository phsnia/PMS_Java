package com.example.pms_java.Applications.Monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.pms_java.Infrastructures.Database.Drizzle;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class MonitorControllerTest {

    private static Drizzle probe(boolean up) {
        return new Drizzle() {
            @Override
            public boolean checkConnection() {
                return up;
            }

            @Override
            public <T> List<T> query(String sql, Class<T> type, Object... params) {
                throw new UnsupportedOperationException();
            }

            @Override
            public int update(String sql, Object... params) {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Test
    void healthReportsOkWhenAllProbesPass() {
        MonitorController controller = new MonitorController(Map.of("ok", probe(true)));

        var response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("ok", response.getBody().get("status"));
        assertEquals(Map.of("ok", "ok"), response.getBody().get("checks"));
    }

    @Test
    void healthReports503WhenAnyProbeFails() {
        MonitorController controller = new MonitorController(Map.of(
                "ok", probe(true),
                "down", probe(false)));

        var response = controller.health();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("error", response.getBody().get("status"));
        assertEquals(Map.of("ok", "ok", "down", "error"), response.getBody().get("checks"));
    }
}
