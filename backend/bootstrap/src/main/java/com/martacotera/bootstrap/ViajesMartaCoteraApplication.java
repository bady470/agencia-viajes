package com.martacotera.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.martacotera")
public class ViajesMartaCoteraApplication {

    public static void main(String[] args) {
        SpringApplication.run(ViajesMartaCoteraApplication.class, args);
    }
}
