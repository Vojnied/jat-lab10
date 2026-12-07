package cz.vsb.fei.jat.controllers;

import java.util.Objects;

import cz.vsb.fei.jat.entities.Person;
import cz.vsb.fei.jat.transactionalscripts.PersonTS;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;

@ApplicationScoped
@FacesConverter(forClass = Person.class, managed = true)
public class PersonConverter implements Converter<Person> {

	public static final String NULL_TEXT = "null";

	@Inject
	private PersonTS personTS;

	@Override
	public Person getAsObject(FacesContext context, UIComponent component, String value) {
		if (Objects.equals(NULL_TEXT, value)) {
			return null;
		}
		long id;
		try {
			id = Long.parseLong(value);
		} catch (NumberFormatException e) {
			throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Cannot convert ID value into object.", "Cannot convert ID value into object."));
		}
		return personTS.findById(id);
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Person value) {
		if (value == null || value.getId() == null) {
			return NULL_TEXT;
		}
		return value.getId().toString();
	}

}
