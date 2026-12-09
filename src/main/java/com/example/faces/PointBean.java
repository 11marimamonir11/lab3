package com.example.faces;

import com.example.model.AreaVersion;
import com.example.service.AreaService;
import com.example.service.CheckService;
import com.example.service.HistoryRow;
import com.example.validation.PointRequest;
import com.example.validation.ValidR;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class PointBean implements Serializable {

    private static final List<Integer> ALLOWED_Y = List.of(-5, -4, -3, -2, -1, 0, 1, 2, 3);

    @Inject
    private CheckService checkService;

    @Inject
    private AreaService areaService;

    @Inject
    private HistoryBean historyBean;

    private final PointRequest point = new PointRequest();
    private HistoryRow lastResult;
    private AreaVersion area;

    @PostConstruct
    void init() {
        area = areaService.currentVersion();
    }

    public void check() {
        lastResult = checkService.checkOne(Faces.user().id(), point);
        area = areaService.currentVersion();
        historyBean.reload();
    }

    public PointRequest getPoint() {
        return point;
    }

    public HistoryRow getLastResult() {
        return lastResult;
    }

    public AreaVersion getArea() {
        return area;
    }

    public List<Integer> getAllowedY() {
        return ALLOWED_Y;
    }

    public List<Double> getAllowedR() {
        return ValidR.ALLOWED;
    }
}
