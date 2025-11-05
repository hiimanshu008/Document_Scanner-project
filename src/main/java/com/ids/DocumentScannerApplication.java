package com.ids;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@EnableMongoAuditing
@SpringBootApplication
public class DocumentScannerApplication {
    public static void main(String[] args) {
        SpringApplication.run(DocumentScannerApplication.class, args);
    }
}
