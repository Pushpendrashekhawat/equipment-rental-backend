package com.offleet.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.TimeZone;

@SpringBootTest
class OffleetApplicationTests {

	// Static block to set timezone before Spring context loads during tests
	static {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		System.setProperty("user.timezone", "UTC");
	}

	@Test
	void contextLoads() {
	}

}
