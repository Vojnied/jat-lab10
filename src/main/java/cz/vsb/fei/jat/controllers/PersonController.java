package cz.vsb.fei.jat.controllers;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import cz.vsb.fei.jat.entities.Person;
import cz.vsb.fei.jat.transactionalscripts.PersonTS;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;

@Named
@SessionScoped
public class PersonController implements Serializable {

	@Serial
  private static final long serialVersionUID = -4854945208036369881L;

	@Getter
	private Person editedPerson;

	@Inject
	private PersonTS personTS;

	public Person save(Person entity) {
		return personTS.save(entity);
	}

	public List<Person> findAll() {
		return personTS.findAll();
	}

	public String edit(Person person) {
		editedPerson = person;
		return "editPerson";
	}

	public String create() {
		editedPerson = new Person();
		return "editPerson";
	}

	public String delete(Person person) {
		personTS.delete(person);
		return "";
	}

	public String save() {
		personTS.save(editedPerson);
		return "persons";
	}
}
