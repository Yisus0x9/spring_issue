package com.empresa.tareas.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class MetricsConfig {

    private static Map<String, Integer> metricaLocal = new HashMap<>();

    public void registrarMetricas(MeterRegistry registry) {
        Counter.builder("app.tareas.created")
               .description("Tareas creadas")
               .register(registry);

        Gauge.builder("app.usuarios.activos", metricaLocal, m -> m.getOrDefault("activos", 0).doubleValue())
             .description("Usuarios activos")
             .register(registry);
    }
}
