package com.justin.app.home_inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories
public class HomeInventoryApplication {

//	@Autowired
//	private CostcoListRepository repository;
//
//	@Autowired
//	private MongoTemplate mongoTemplate;

	public static void main(String[] args) {
		SpringApplication.run(HomeInventoryApplication.class, args);

	}

//	@Override
//	public void run(String... args) throws Exception {
//		BasicQuery query = new BasicQuery("{itemName: {$eq : 'aata'}}");
//		final List<CostcoItem> costcoItems = mongoTemplate.find(query, CostcoItem.class);
//		final List<CostcoItem> updated = costcoItems.stream()
//				.filter(item -> Objects.isNull(item.getCreatedAt()))
//				.map(item -> { item.setCreatedAt(LocalDateTime.now(ZoneId.of("UTC")));
//				return item;})
//				.toList();
//
////		CostcoItem list = CostcoItem.builder()
////				.unit("Kg")
////				.quantity(4.0)
////				.itemName("aata")
////				.location("kitcher_store_room")
////				.createdAt(LocalDateTime.now(ZoneId.of("UTC")))
////				.build();
//		repository.saveAll(updated);
//	}
}
