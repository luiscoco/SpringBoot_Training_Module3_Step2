package com.luxoft.flights;

import com.luxoft.flights.services.DataLoader;
import com.luxoft.flights.services.DatabaseConnection;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class FlightsApplication {

    @Bean
    @Profile("dev")
    public DatabaseConnection devDatabaseConnection() {
        return new DatabaseConnection("DEV-DB", "username", "password");
    }

    @Bean
    @Profile("prod")
    public DatabaseConnection prodDatabaseConnection() {
        return new DatabaseConnection("PROD-DB-URL", "username", "password");
    }

    public static void main(String[] args) {
        SpringApplication.run(FlightsApplication.class, args);
    }

    @Bean
    @Profile("!test")
    CommandLineRunner runner(DataLoader dataLoader) {
        return args -> {
            dataLoader.loadData();
            System.out.println("Data loaded successfully.");
        };
    }

}
