package com.rvneto.broker.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class BrokerIdentityApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BrokerIdentityApiApplication.class, args);
    }
}
