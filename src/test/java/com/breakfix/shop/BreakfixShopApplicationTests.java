package com.breakfix.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.springframework.beans.factory.annotation.Value;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BreakfixShopApplicationTests {

	@Test
	void labBindsToLoopback(@Value("${server.address}") String address) {
		assertEquals("127.0.0.1", address);
	}

}
