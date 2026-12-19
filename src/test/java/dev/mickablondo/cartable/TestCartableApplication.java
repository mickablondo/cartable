package dev.mickablondo.cartable;

import org.springframework.boot.SpringApplication;

public class TestCartableApplication {

	static void main(String[] args) {
		SpringApplication.from(CartableApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
