package com.example.service;

import com.example.model.AppUser;
import com.example.model.AreaVersion;
import com.example.model.CheckResult;
import com.example.model.IdempotencyRequest;
import com.example.validation.PointBatch;
import com.example.validation.PointRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class CheckService {
    @PersistenceContext
    private EntityManager em;                 //jpa object works with entities

    @Inject
    private Validator validator;

    @Inject
    private AreaService areaService;

    @Inject
    private Event<HistoryChanged> historyChanged;

    public record Previous(String requestHash, List<HistoryRow> results) {
    }

    @Transactional
    public HistoryRow checkOne(long userId, PointRequest point) {
        return check(userId, new PointBatch(List.of(point)), null, null).getFirst();
    }

    @Transactional
    public List<HistoryRow> check(long userId, PointBatch batch, String idemKey, String requestHash) {
        validate(batch);
        AppUser user = em.getReference(AppUser.class, userId);

        IdempotencyRequest request = null;
        if (idemKey != null) {
            request = new IdempotencyRequest(user, idemKey, requestHash);
            em.persist(request);
            em.flush();
        }

        AreaVersion version = areaService.currentVersion();
        List<HistoryRow> views = new ArrayList<>();
        for (PointRequest p : batch.points()) {
            boolean hit = Geometry.isHit(p.getX(), p.getY(), p.getR(),
                    version.getOffsetX(), version.getOffsetY(), version.getAngleDeg());
            CheckResult result = new CheckResult(user, version, request, p.getX(), p.getY(), p.getR(), hit);
            em.persist(result);
            views.add(toView(result));
        }
        em.flush();
        historyChanged.fire(new HistoryChanged(userId));
        return views;
    }

    @Transactional
    public Optional<Previous> findPrevious(long userId, String idemKey) {
        List<IdempotencyRequest> found = em.createQuery(
                        "select q from IdempotencyRequest q where q.user.id = :uid and q.key = :key",
                        IdempotencyRequest.class)
                .setParameter("uid", userId)
                .setParameter("key", idemKey)
                .getResultList();
        if (found.isEmpty()) {
            return Optional.empty();
        }
        IdempotencyRequest request = found.getFirst();
        List<HistoryRow> results = em.createQuery(
                        "select c from CheckResult c join fetch c.areaVersion"
                                + " where c.request = :req order by c.id", CheckResult.class)
                .setParameter("req", request)
                .getResultList()
                .stream()
                .map(CheckService::toView)
                .toList();
        return Optional.of(new Previous(request.getRequestHash(), results));
    }

    private void validate(PointBatch batch) {
        Set<ConstraintViolation<PointBatch>> violations = validator.validate(batch);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    private static HistoryRow toView(CheckResult c) {
        AreaVersion v = c.getAreaVersion();
        return new HistoryRow(c.getId(), c.getX(), c.getY(), c.getR(), c.isHit(), c.getCreatedAt(), v.getId(), v.getNumber());
    }
}
