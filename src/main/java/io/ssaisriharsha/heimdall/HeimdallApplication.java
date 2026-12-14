package io.ssaisriharsha.heimdall;

import io.ssaisriharsha.heimdall.security.tokenManagement.KeyLoader;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class HeimdallApplication {

	public static void main(String[] args) {
		SpringApplication.run(HeimdallApplication.class, args);
	}

	@Bean
	public CommandLineRunner runner() {
		return (args)->{
			System.out.println(KeyLoader.loadPrivateKey("/home/harsha/Desktop/heimdall/src/main/resources/private_key.pem"));
		};
	}

}
