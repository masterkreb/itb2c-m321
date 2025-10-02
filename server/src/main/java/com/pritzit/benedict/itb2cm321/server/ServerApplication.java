package com.pritzit.benedict.itb2cm321.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(
        basePackages = {
                "com.pritzit.benedict.itb2cm321.server", // The server package
                "com.pritzit.benedict.itb2cm321.common"  // The common package, including all services and components
        })
public class ServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }

}
