package com.breakfix.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.breakfix.shop.redlab")
public class BreakfixShopApplication {

	public static void main(String[] args) {
		SpringApplication.run(BreakfixShopApplication.class, args);
	}

}
