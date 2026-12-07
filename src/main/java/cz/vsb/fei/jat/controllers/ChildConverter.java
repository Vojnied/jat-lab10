package cz.vsb.fei.jat.controllers;

import cz.vsb.fei.jat.entities.Child;
import cz.vsb.fei.jat.repositoris.ChildRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;

@ApplicationScoped
@FacesConverter(forClass = Child.class, managed = true)
public class ChildConverter implements Converter<Child> {

    @Inject
    private ChildRepository childRepository;

    @Override
    public Child getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty() || value.equals("null")) {
            return null;
        }
        try {
            Long id = Long.valueOf(value);
            return childRepository.findById(id);
        } catch (NumberFormatException e) {
            throw new ConverterException("Cannot parse", e);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Child value) {
        if (value != null) {
            return value.getId().toString();
        }
        return "null";
    }
}
