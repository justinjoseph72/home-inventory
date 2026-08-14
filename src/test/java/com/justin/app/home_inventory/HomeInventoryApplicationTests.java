package com.justin.app.home_inventory;

import com.justin.app.home_inventory.config.ContainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.mongodb.MongoDBContainer;

@SpringBootTest
@Import(ContainerConfig.class)
class HomeInventoryApplicationTests {

	@Autowired
	private MongoDBContainer mongoDBContainer;

	@Test
	void contextLoads() {
	}

}
