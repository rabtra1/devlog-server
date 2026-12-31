package ru.rabtra.devlogtelegram;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@ConfigurationPropertiesScan
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class DevlogTelegramApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevlogTelegramApplication.class, args);
    }

}
