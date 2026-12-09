package com.example.faces;

import com.example.model.AreaVersion;
import com.example.service.AreaService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@RequestScoped
public class VersionBean {
    @Inject
    private AreaService areaService;

    private Long id;
    private AreaVersion version;

    public void load() {
        version = id == null ? null : areaService.findVersion(id).orElse(null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AreaVersion getVersion() {
        return version;
    }
}
