package com.pfm.pfmgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = "com.pfm")
@EnableDiscoveryClient
public class PfmGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(PfmGatewayApplication.class, args);
    }

}
