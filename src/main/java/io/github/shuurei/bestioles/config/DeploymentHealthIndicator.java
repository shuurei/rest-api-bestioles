package io.github.shuurei.bestioles.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class DeploymentHealthIndicator implements HealthIndicator {
    private final boolean down;

    public DeploymentHealthIndicator(@Value("${HEALTH:up}") String health) {
        this.down = "down".equalsIgnoreCase(health);
    }

    @Override
    public Health health() {
        return down ? Health.down().build() : Health.up().build();
    }
}
