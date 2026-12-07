package cz.vsb.fei.jat.repositoris;

import cz.vsb.fei.jat.entities.Child;
import cz.vsb.fei.jat.entities.Child_;
import jakarta.data.repository.Repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.SortMeta;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

//@ApplicationScoped
@Repository
public class ChildRepository extends MyRepository<Child> {


    @Override
    protected Class<Child> getEntityClass() {
        return Child.class;
    }

    public long count(Map<String, FilterMeta> filters) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Child> root = cq.from(Child.class);
        cq.select(cb.count(root));
        Predicate p = createFilter(filters, cb, root);
        if (p != null) {
            cq.where(p);
        }
        TypedQuery<Long> query = em.createQuery(cq);
        return query.getSingleResult();
    }

    public List<Child> find(int start, int size, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filters) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Child> cq = cb.createQuery(Child.class);
        Root<Child> root = cq.from(Child.class);
        Predicate p = createFilter(filters, cb, root);
        if (p != null) {
            cq.where(p);
        }
        TypedQuery<Child> query = em.createQuery(cq);

        EntityGraph<Child> childEntityGraph = em.createEntityGraph(Child.class);
        childEntityGraph.addAttributeNode(Child_.TRICYCLES);

        return query.setFirstResult(start).setHint("jakarta.persistence.fetchgraph", childEntityGraph)
            .setMaxResults(size).getResultList();
    }

    private Predicate createFilter(Map<String, FilterMeta> filters,
                                   CriteriaBuilder cb,
                                   Root<Child> root) {
        if (filters.containsKey(Child_.NAME)) {
            String[] parts = filters.get(Child_.NAME).getFilterValue().toString().split(" ");
            List<String> simple = Stream.of(parts)
                .filter(s -> !s.trim().isEmpty())
                .filter(s -> !s.startsWith("-"))
                .filter(s -> !s.startsWith("+")).toList();
            List<String> yes = Stream.of(parts)
                .filter(s -> !s.trim().isEmpty())
                .filter(s -> s.startsWith("+"))
                .map(s -> s.substring(1))
                .toList();
            List<String> no = Stream.of(parts)
                .filter(s -> !s.trim().isEmpty())
                .filter(s -> s.startsWith("-"))
                .map(s -> s.substring(1))
                .toList();
            List<Predicate> and = new ArrayList<>();
            yes.stream().map(s -> cb.like(root.get(Child_.name)
                , "%" + s+ "%")).forEach(and::add);
            no.stream().map(s -> cb.not(cb.like(root.get(Child_.name)
                , "%" + s+ "%"))).forEach(and::add);
            Predicate or = cb.or(simple.stream().map(s -> cb.like(root.get(Child_.name)
                , "%" + s+ "%")).toList().toArray(new Predicate[0]) );
            and.add(or);
            return cb.and(and.toArray(new Predicate[0]));
        }
        return null;
    }
}
