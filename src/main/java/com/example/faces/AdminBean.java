package com.example.faces;

import com.example.model.AreaDraft;
import com.example.model.AreaVersion;
import com.example.service.AreaService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.OptimisticLockException;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class AdminBean implements Serializable {
    @Inject
    private AreaService areaService;

    private AreaDraft draft;
    private boolean conflict;

    @PostConstruct
    void init() {
        requireAdmin();
        draft = areaService.loadDraft();
    }

    public void save() {
        requireAdmin();
        try {
            draft = areaService.saveDraft(draft);
            conflict = false;
            Faces.info("Черновик сохранён (версия черновика " + draft.getVersion() + ")");
        } catch (OptimisticLockException e) {
            conflict();
        }
    }

    public void publish() {
        requireAdmin();
        try {
            AreaVersion version = areaService.publish(draft, Faces.user().id());
            draft = areaService.loadDraft();
            conflict = false;
            Faces.info("Опубликована версия области " + version.getNumber());
        } catch (OptimisticLockException e) {
            conflict();
        }
    }

    public void reloadLatest() {
        draft = areaService.loadDraft();
        conflict = false;
    }

    private void conflict() {
        conflict = true;
        Faces.error("Конфликт: черновик уже изменён в другой вкладке. "
                + "Ничего не сохранено, ваши значения остались в форме.");
    }

    private static void requireAdmin() {
        if (!Faces.user().isAdmin()) {
            throw new SecurityException("Admin only");
        }
    }

    public AreaDraft getDraft() {
        return draft;
    }

    public boolean isConflict() {
        return conflict;
    }

    public List<AreaVersion> getVersions() {
        return areaService.allVersions();
    }
}
