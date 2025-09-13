package fr.norsys.sinaf.ttv;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@EnableFeignClients
@SpringBootApplication
public class TeleTravailApplication {

    public static void main(final String[] args) {
        SpringApplication.run(TeleTravailApplication.class, args);
    }
}