package io.github.shuurei.bestioles.runner;

import io.github.shuurei.bestioles.config.ShelterProperties;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DisplayShelter implements ApplicationRunner {
    private final ShelterProperties properties;

    public DisplayShelter(ShelterProperties properties) {
        this.properties = properties;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        StringBuilder msg = new StringBuilder();

        msg.append(String.format("%s is the max capacity of the %s", properties.maxCapacity(), properties.name()));

        if (properties.maxCapacity() > 40) {
            msg.append("\nWOOOOOOW ! ARE YOU BILL GATES FOR HAVING THIS SHELTER ?!!");
        } else if (properties.maxCapacity() > 20) {
            msg.append("\nWow ! That's a huge shelter !!");
        }

        System.out.println(msg);
    }
}