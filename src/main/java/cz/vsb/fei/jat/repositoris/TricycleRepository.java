package cz.vsb.fei.jat.repositoris;

import cz.vsb.fei.jat.entities.Tricycle;
import jakarta.data.repository.Repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.io.Serializable;
import java.util.List;

//@ApplicationScoped
@Repository
public class TricycleRepository extends MyRepository<Tricycle> {


    @Override
    protected Class<Tricycle> getEntityClass() {
        return Tricycle.class;
    }
}
