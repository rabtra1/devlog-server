package ru.rabtra.devlogapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        scanBasePackages = {
                "ru.rabtra.devlogcommon",
                "ru.rabtra.devlogapi"
        }
)
public class DevlogApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevlogApiApplication.class, args);
    }

}
