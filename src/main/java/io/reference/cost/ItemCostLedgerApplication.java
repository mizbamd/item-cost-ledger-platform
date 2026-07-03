package io.reference.cost;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ItemCostLedgerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ItemCostLedgerApplication.class, args);
    }
}
