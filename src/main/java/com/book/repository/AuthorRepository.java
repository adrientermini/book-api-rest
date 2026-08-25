package com.book.repository;

import com.book.dto.AuthorFilter;
import com.book.entity.AuthorEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class AuthorRepository implements PanacheRepository<AuthorEntity> {

    public List<AuthorEntity> searchByFilters(AuthorFilter filter) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<AuthorEntity> query = cb.createQuery(AuthorEntity.class);
        Root<AuthorEntity> root = query.from(AuthorEntity.class);

        List<Predicate> predicates = new ArrayList<>();

        if (!StringUtils.isBlank(filter.getName())) {
            String pattern = "%" + filter.getName().toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("firstName")), pattern),
                    cb.like(cb.lower(root.get("lastName")), pattern)
            ));
        }

        query.where(predicates.toArray(new Predicate[0]));

        return getEntityManager().createQuery(query).getResultList();
    }
}
