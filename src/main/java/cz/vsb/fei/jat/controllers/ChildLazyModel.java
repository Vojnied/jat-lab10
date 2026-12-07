package cz.vsb.fei.jat.controllers;

import cz.vsb.fei.jat.entities.Child;
import cz.vsb.fei.jat.repositoris.ChildRepository;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

import java.util.List;
import java.util.Map;

public class ChildLazyModel extends LazyDataModel<Child> {

    private final ChildRepository childRepository;

    public ChildLazyModel(ChildRepository childRepository) {
        this.childRepository = childRepository;
    }

    @Override
    public int count(Map<String, FilterMeta> filterBy) {
        return (int)childRepository.count(filterBy);
    }

    @Override
    public List<Child> load(int first, int pageSize, Map<String, SortMeta> sortBy
        , Map<String, FilterMeta> filterBy) {
        return childRepository.find(first, pageSize,
            sortBy, filterBy);
    }
}
