package ro.zizicu.nwbase.service.impl;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

import ro.zizicu.nwbase.entity.IdentityOwner;
import ro.zizicu.nwbase.exceptions.EntityAlreadyExistsException;
import ro.zizicu.nwbase.exceptions.EntityNotFoundException;
import ro.zizicu.nwbase.service.CrudService;

@Slf4j
@RequiredArgsConstructor
public abstract class CrudServiceImpl<Entity extends IdentityOwner<ID>,
							  ID extends Serializable> 
	implements CrudService<Entity, ID>

{
	@Autowired
	private final CrudRepository<Entity, ID> repository;

	protected CrudRepository<Entity, ID> getRepository() {
		return repository;
	}

	@Override
	@Transactional
	public void delete(ID id) {
		Entity entity = repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("entity with id " + id + " not found"));
		log.info("delete: {} id {}", entity.getClass().getName(), id);
		repository.delete(entity);
	}

	/**
	 * Creates a new row. save() alone would silently update the row when the id is already in use.
	 */
	@Override
	@Transactional
	public Entity create(Entity entity) {
		ID id = entity.getId();
		log.info("create {} id {}", entity.getClass().getName(), id);
		if(id != null && repository.existsById(id))
			throw new EntityAlreadyExistsException("entity with id " + id + " already exists");
		return transform(repository.save(entity));
	}

	@Override
	public List<Entity> loadAll() {
		if(log.isInfoEnabled()) log.info("load all entities");
		List<Entity> entities = new ArrayList<>();

		for(Entity e : repository.findAll())
			entities.add(e);

		return entities.stream().map(this::transform).toList();
	}

	@Override
	public Entity load(ID id) {
		if(log.isInfoEnabled()) log.info("load entity with id {}", id);
		Optional<Entity> entity = repository.findById(id);
		if(entity.isEmpty()) {
			log.info("entity with id {} not found", id);
			throw new EntityNotFoundException("entity with id " + id + " not found");
		}
		return transform(entity.get());
	}

	protected abstract Entity transform(Entity e);

}
