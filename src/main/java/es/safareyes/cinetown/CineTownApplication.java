package es.safareyes.cinetown;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "es.safareyes.cinetown.client")
public class CineTownApplication {

    public static void main(String[] args) {
        SpringApplication.run(CineTownApplication.class, args);
    }

}
