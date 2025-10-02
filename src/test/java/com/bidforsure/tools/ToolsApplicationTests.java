package com.bidforsure.tools;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.TimeZone;

@SpringBootTest
class ToolsApplicationTests {

	// Static block to set timezone before Spring context loads during tests
	static {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		System.setProperty("user.timezone", "UTC");
	}

	@Test
	void contextLoads() {
	}

}
