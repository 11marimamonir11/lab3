package com.example.service;

import com.example.model.AppUser;
import com.example.model.AreaDraft;
import com.example.model.AreaVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class AreaService {
    @PersistenceContext
    private EntityManager em;

    public AreaVersion currentVersion() {
        return em.createQuery("select v from AreaVersion v order by v.number desc", AreaVersion.class)
                .setMaxResults(1)
                .getSingleResult();
    }

    public Optional<AreaVersion> findVersion(long id) {
        return em.createQuery("select v from AreaVersion v left join fetch v.publishedBy where v.id = :id",
                        AreaVersion.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    public List<AreaVersion> allVersions() {
        return em.createQuery("select v from AreaVersion v order by v.number", AreaVersion.class)
                .getResultList();
    }

    public AreaDraft loadDraft() {
        return em.find(AreaDraft.class, AreaDraft.ID);
    }

    @Transactional
    public AreaDraft saveDraft(AreaDraft edited) {
        AreaDraft managed = em.merge(edited);
        em.flush();
        return managed;
    }

    @Transactional
    public AreaVersion publish(AreaDraft edited, long adminId) {
        AreaDraft draft = em.merge(edited);
        em.lock(draft, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        int next = currentVersion().getNumber() + 1;
        AreaVersion version = new AreaVersion(next, draft, em.getReference(AppUser.class, adminId));
        em.persist(version);
        em.flush();
        return version;
    }
}
