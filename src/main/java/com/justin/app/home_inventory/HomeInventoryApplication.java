package com.justin.app.home_inventory;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

import com.justin.app.home_inventory.data.model.inventory.CostcoItem;
import com.justin.app.home_inventory.data.model.inventory.CostcoListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories
public class HomeInventoryApplication implements CommandLineRunner {

	@Autowired
	private CostcoListRepository repository;

	@Autowired
	private MongoTemplate mongoTemplate;

	public static void main(String[] args) {
		SpringApplication.run(HomeInventoryApplication.class, args);

	}

	@Override
	public void run(String... args) throws Exception {
		BasicQuery query = new BasicQuery("{itemName: {$eq : 'aata'}}");
		final List<CostcoItem> costcoItems = mongoTemplate.find(query, CostcoItem.class);
		final List<CostcoItem> updated = costcoItems.stream()
				.filter(item -> Objects.isNull(item.getCreatedAt()))
				.map(item -> { item.setCreatedAt(LocalDateTime.now(ZoneId.of("UTC")));
				return item;})
				.toList();

//		CostcoItem list = CostcoItem.builder()
//				.unit("Kg")
//				.quantity(4.0)
//				.itemName("aata")
//				.location("kitcher_store_room")
//				.createdAt(LocalDateTime.now(ZoneId.of("UTC")))
//				.build();
		repository.saveAll(updated);
	}
}
