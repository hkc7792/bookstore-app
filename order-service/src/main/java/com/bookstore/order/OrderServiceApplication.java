package com.bookstore.order;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OrderServiceApplication {

    public static void main(String[] args) {

        /*
         * Even if your Docker Compose container uses postgres:16-alpine with
         * TZ=Asia/Kolkata,
         * the PostgreSQL JDBC driver reads TimeZone.getDefault()
         * from your Windows Java process and sends SET TimeZone = 'Asia/Calcutta'
         * before Flyway connects.
         */
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
