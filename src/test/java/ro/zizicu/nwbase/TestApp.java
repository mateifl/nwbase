package ro.zizicu.nwbase;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.CrudRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import ro.zizicu.nwbase.controller.CrudOperationsController;
import ro.zizicu.nwbase.entity.IdentityOwner;
import ro.zizicu.nwbase.service.CrudService;
import ro.zizicu.nwbase.service.impl.CrudServiceImpl;

/** A minimal service built on the base classes. */
@SpringBootApplication
@EnableJpaRepositories(considerNestedRepositories = true)
class TestApp {

	@Entity(name = "Item") @Getter @Setter
	static class Item implements IdentityOwner<Integer> {
		@Id @GeneratedValue private Integer id;
		@NotBlank private String name;
		@Override public String getEntityName() { return "Item"; }
	}

	@Entity(name = "Child") @Getter @Setter
	static class Child {
		@Id @GeneratedValue private Integer id;
		@ManyToOne private Item item;
	}

	interface ItemRepository extends CrudRepository<Item, Integer> {}
	interface ChildRepository extends CrudRepository<Child, Integer> {}
	interface ItemService extends CrudService<Item, Integer> {}

	@Service
	static class ItemServiceImpl extends CrudServiceImpl<Item, Integer> implements ItemService {
		ItemServiceImpl(ItemRepository repository) { super(repository); }
		@Override protected Item transform(Item e) { return e; }
	}

	@RestController
	@RequestMapping("items")
	static class ItemController extends CrudOperationsController<Item, ItemService, Integer> {
		ItemController(ItemService service) { super(service); }
	}

	/** Like the catch-all in the product service: it must not hide the shared handler. */
	@ControllerAdvice
	static class CatchAll {
		@ExceptionHandler(Exception.class)
		ResponseEntity<String> any(Exception e) { return ResponseEntity.internalServerError().body("catch-all"); }
	}
}
