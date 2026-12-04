package br.com.loteria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(
		scanBasePackages = "br.com.loteria",
		exclude = UserDetailsServiceAutoConfiguration.class)
@EntityScan("br.com.loteria")
public class LoteriaApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoteriaApplication.class, args);
	}
}
