package cz.vsb.fei.jat.repositoris;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import cz.vsb.fei.jat.entities.Person;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PersonRepository implements Serializable {

	@Serial
  private static final long serialVersionUID = -220112245841041832L;

	@PersistenceContext
	private EntityManager em;

	public Person findById(Long id) {
		return em.find(Person.class, id);
	}

	@Transactional
	public Person save(Person entity) {
		if (entity.getId() == null || entity.getId() == 0) {
			em.persist(entity);
			return entity;
		} else {
			return em.merge(entity);
		}
	}

	public List<Person> findAll() {
		return em.createQuery("select p from Person p", Person.class).getResultList();
	}

	@Transactional
	public void delete(Person entity) {
		em.remove(refresh(entity));

	}
	
	public Person refresh(Person person) {
		return em.find(Person.class, person.getId());
	}
}
