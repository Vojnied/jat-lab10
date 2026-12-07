package cz.vsb.fei.jat.transactionalscripts;

import cz.vsb.fei.jat.entities.Person;
import cz.vsb.fei.jat.repositoris.PersonRepository;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class PersonTS implements Serializable {

	@Serial
  private static final long serialVersionUID = 5431735653459156669L;
	@Inject
	private PersonRepository personRepository;

	@PostConstruct
	public void init() {
		Person ada = new Person("Ada Lovelace");
		Person alan = new Person("Alan Turing");
		Person john = new Person("John J. Hopfield", ada);
		save(ada);
		save(alan);
		save(john);
		log.info("Default data initialized.");
	}

	public Person save(Person entity) {
		return personRepository.save(entity);
	}

	public Person findById(Long id) {
		return personRepository.findById(id);
	}

	public List<Person> findAll() {
		return personRepository.findAll();
	}

	public void delete(Person entity) {
		personRepository.delete(entity);
	}

	public Person refresh(Person person) {
		return personRepository.refresh(person);
	}

}
