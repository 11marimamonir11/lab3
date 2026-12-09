package com.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ApplicationScoped
public class HistoryService {
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "time", "c.createdAt",
            "x", "c.x",
            "y", "c.y",
            "r", "c.r",
            "hit", "c.hit",
            "version", "v.number");

    private static final String SELECT_ROW = "select new com.example.service.HistoryRow("
            + "c.id, c.x, c.y, c.r, c.hit, c.createdAt, v.id, v.number) ";

    @PersistenceContext
    private EntityManager em;

    public List<HistoryRow> page(long userId, HistoryFilter filter, String sort, boolean ascending,
                                 int first, int size) {
        String column = SORT_COLUMNS.getOrDefault(sort, "c.createdAt");
        String direction = ascending ? " asc" : " desc";
        String jpql = SELECT_ROW + from(filter) + " order by " + column + direction + ", c.id" + direction;
        TypedQuery<HistoryRow> query = em.createQuery(jpql, HistoryRow.class);
        bind(query, userId, filter);
        return query.setFirstResult(first).setMaxResults(size).getResultList();
    }

    public long count(long userId, HistoryFilter filter) {
        TypedQuery<Long> query = em.createQuery("select count(c) " + from(filter), Long.class);
        bind(query, userId, filter);
        return query.getSingleResult();
    }

    @Transactional
    public void export(long userId, Consumer<HistoryRow> consumer) {
        TypedQuery<HistoryRow> query = em.createQuery(
                SELECT_ROW + from(HistoryFilter.NONE) + " order by c.id", HistoryRow.class);
        bind(query, userId, HistoryFilter.NONE);
        query.setHint("org.hibernate.fetchSize", 200);
        try (Stream<HistoryRow> rows = query.getResultStream()) {
            rows.forEach(consumer);
        }
    }

    private static String from(HistoryFilter f) {
        StringBuilder jpql = new StringBuilder("from CheckResult c join c.areaVersion v where c.user.id = :uid");
        if (f.versionId() != null) {
            jpql.append(" and v.id = :versionId");
        }
        if (f.hit() != null) {
            jpql.append(" and c.hit = :hit");
        }
        if (f.from() != null) {
            jpql.append(" and c.createdAt >= :from");
        }
        if (f.to() != null) {
            jpql.append(" and c.createdAt <= :to");
        }
        return jpql.toString();
    }

    private static void bind(TypedQuery<?> query, long userId, HistoryFilter f) {
        query.setParameter("uid", userId);
        if (f.versionId() != null) {
            query.setParameter("versionId", f.versionId());
        }
        if (f.hit() != null) {
            query.setParameter("hit", f.hit());
        }
        if (f.from() != null) {
            query.setParameter("from", f.from());
        }
        if (f.to() != null) {
            query.setParameter("to", f.to());
        }
    }
}
