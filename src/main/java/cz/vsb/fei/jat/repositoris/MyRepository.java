package cz.vsb.fei.jat.repositoris;

import cz.vsb.fei.jat.entities.Child;
import cz.vsb.fei.jat.entities.MyEntity;
import jakarta.data.repository.Repository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.io.Serializable;
import java.util.List;

//@ApplicationScoped
@Repository
public abstract class MyRepository<T extends MyEntity> implements Serializable {

    @PersistenceContext
    protected EntityManager em;

    public T findById(Long id) {
        return em.find(getEntityClass(), id);
    }

    @Transactional
    public T save(T entity) {
        if (entity.getId() == null || entity.getId() == 0) {
            em.persist(entity);
            return entity;
        } else {
            return em.merge(entity);
        }
    }

    public List<T> findAll() {
        return em.createQuery("select c from " + getEntityClass().getSimpleName() + " c", getEntityClass()).getResultList();
    }

    @Transactional
    public void delete(T entity) {
        em.remove(refresh(entity));

    }

    public T refresh(T tricycle) {
        return em.find(getEntityClass(), tricycle.getId());
    }


    protected abstract Class<T> getEntityClass();
}
