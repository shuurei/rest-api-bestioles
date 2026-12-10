package io.github.shuurei.bestioles.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;

import static org.assertj.core.api.Assertions.assertThat;

class DeploymentHealthIndicatorTest {
    @Test
    void shouldBeHealthyByDefault() {
        assertThat(new DeploymentHealthIndicator("up").health().getStatus()).isEqualTo(Status.UP);
    }

    @Test
    void shouldSupportIncidentDrillRegardlessOfCase() {
        assertThat(new DeploymentHealthIndicator("DOWN").health().getStatus()).isEqualTo(Status.DOWN);
    }
}
