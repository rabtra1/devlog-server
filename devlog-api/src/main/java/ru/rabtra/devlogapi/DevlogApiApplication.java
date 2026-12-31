package ru.rabtra.devlogapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@SpringBootApplication(
        scanBasePackages = {
                "ru.rabtra.devlogcommon",
                "ru.rabtra.devlogapi"
        }
)
@EntityScan("ru.rabtra.devlogcommon.model")
public class DevlogApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevlogApiApplication.class, args);
    }

}
