package com.book.repository;

import com.book.dto.BookFilter;
import com.book.entity.BookEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.*;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class BookRepository implements PanacheRepository<BookEntity> {

    public List<BookEntity> searchByFilters(BookFilter filter) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<BookEntity> query = cb.createQuery(BookEntity.class);
        Root<BookEntity> root = query.from(BookEntity.class);

        List<Predicate> predicates = new ArrayList<>();

        if (!StringUtils.isBlank(filter.getTitle())) {
            String pattern = "%" + filter.getTitle().toLowerCase() + "%";
            predicates.add(cb.like(cb.lower(root.get("title")), pattern));
        }

        if (filter.getGenre() != null) {
            predicates.add(cb.equal(root.get("genre"), filter.getGenre()));
        }

        if (filter.getReleaseDate() != null) {
            predicates.add(cb.equal(root.get("releaseDate"), filter.getReleaseDate()));
        }

        if (!StringUtils.isBlank(filter.getAuthor())) {
            String pattern = "%" + filter.getAuthor().toLowerCase() + "%";
            Join<?, ?> authorJoin = root.join("author");
            predicates.add(cb.or(
                    cb.like(cb.lower(authorJoin.get("firstName")), pattern),
                    cb.like(cb.lower(authorJoin.get("lastName")), pattern)
            ));
        }

        query.where(predicates.toArray(new Predicate[0]));

        return getEntityManager().createQuery(query).getResultList();
    }
}
