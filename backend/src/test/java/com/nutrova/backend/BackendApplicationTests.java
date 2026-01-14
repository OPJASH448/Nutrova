package com.nutrova.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.data.mongodb.auto-index-creation=false",
		"spring.data.mongodb.database=nutrova_test",
		"spring.data.mongodb.uri=mongodb://localhost:27017/nutrova_test",
		"spring.mongodb.database=nutrova_test",
		"spring.mongodb.uri=mongodb://localhost:27017/nutrova_test"
})
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
