package com.example.faces;

import com.example.model.AreaVersion;
import com.example.service.AreaService;
import com.example.service.HistoryFilter;
import com.example.service.HistoryRow;
import com.example.service.HistoryService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Named
@ViewScoped
public class HistoryBean implements Serializable {
    private static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Inject
    private HistoryService historyService;

    @Inject
    private AreaService areaService;

    private Long versionId;
    private String result = "all";
    private LocalDateTime from;
    private LocalDateTime to;

    private String sort = "time";
    private boolean ascending;
    private int page;

    private List<HistoryRow> rows;
    private long total;
    private List<AreaVersion> versions;

    @PostConstruct
    public void reload() {
        long userId = Faces.user().id();
        HistoryFilter filter = new HistoryFilter(versionId, hitFilter(), toInstant(from), toInstant(to));
        total = historyService.count(userId, filter);
        page = Math.min(page, getPageCount() - 1);
        rows = historyService.page(userId, filter, sort, ascending, page * PAGE_SIZE, PAGE_SIZE);
        versions = areaService.allVersions();
    }

    public void applyFilter() {
        page = 0;
        reload();
    }

    public void sortBy(String column) {
        ascending = column.equals(sort) && !ascending;
        sort = column;
        page = 0;
        reload();
    }

    public void next() {
        page++;
        reload();
    }

    public void previous() {
        page = Math.max(0, page - 1);
        reload();
    }

    public String format(Instant instant) {
        return TIME.format(instant.atZone(ZoneId.systemDefault()));
    }

    public String sortMark(String column) {
        if (!column.equals(sort)) {
            return "";
        }
        return ascending ? " ▲" : " ▼";
    }

    private Boolean hitFilter() {
        return switch (result) {
            case "hit" -> Boolean.TRUE;
            case "miss" -> Boolean.FALSE;
            default -> null;
        };
    }

    private static Instant toInstant(LocalDateTime time) {
        return time == null ? null : time.atZone(ZoneId.systemDefault()).toInstant();
    }

    public int getPageCount() {
        return (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    public List<HistoryRow> getRows() {
        return rows;
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public List<AreaVersion> getVersions() {
        return versions;
    }

    public Long getVersionId() {
        return versionId;
    }

    public void setVersionId(Long versionId) {
        this.versionId = versionId;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public LocalDateTime getFrom() {
        return from;
    }

    public void setFrom(LocalDateTime from) {
        this.from = from;
    }

    public LocalDateTime getTo() {
        return to;
    }

    public void setTo(LocalDateTime to) {
        this.to = to;
    }
}
