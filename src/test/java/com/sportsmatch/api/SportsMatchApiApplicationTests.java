package com.sportsmatch.api;

import com.sportsmatch.api.config.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SportsMatchApiApplicationTests {

	@Test
	void contextLoads() {
	}
}