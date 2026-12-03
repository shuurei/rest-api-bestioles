package io.github.shuurei.bestioles.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {
    @Bean
    public static Clock clock() {
        return Clock.system(ZoneId.of("Europe/Paris"));
    }
}
