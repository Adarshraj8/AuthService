package UberBackend.UberProject_AuthService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
@EntityScan(basePackages = {
//	    "UberBackend.UberProject_AuthService.models",  // your local entities (if any)
	    "UberBackend.UberProject_EntityService.models" // external JAR entities
	})
@EnableDiscoveryClient
public class UberProjectAuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UberProjectAuthServiceApplication.class, args);
	}

}
