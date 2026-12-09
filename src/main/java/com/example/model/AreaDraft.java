package com.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

@Entity
@Table(name = "area_draft")
public class AreaDraft implements Serializable {
    public static final long ID = 1L;

    @Id
    private Long id;

    @NotNull
    @DecimalMin(value = "-3", message = "Сдвиг должен быть от -3 до 3")
    @DecimalMax(value = "3", message = "Сдвиг должен быть от -3 до 3")
    @Column(name = "offset_x", nullable = false)
    private Double offsetX;

    @NotNull
    @DecimalMin(value = "-3", message = "Сдвиг должен быть от -3 до 3")
    @DecimalMax(value = "3", message = "Сдвиг должен быть от -3 до 3")
    @Column(name = "offset_y", nullable = false)
    private Double offsetY;

    @NotNull
    @DecimalMin(value = "-360", message = "Угол должен быть от -360 до 360")
    @DecimalMax(value = "360", message = "Угол должен быть от -360 до 360")
    @Column(name = "angle_deg", nullable = false)
    private Double angleDeg;

    @Version
    private long version;

    public Long getId() {
        return id;
    }

    public Double getOffsetX() {
        return offsetX;
    }

    public void setOffsetX(Double offsetX) {
        this.offsetX = offsetX;
    }

    public Double getOffsetY() {
        return offsetY;
    }

    public void setOffsetY(Double offsetY) {
        this.offsetY = offsetY;
    }

    public Double getAngleDeg() {
        return angleDeg;
    }

    public void setAngleDeg(Double angleDeg) {
        this.angleDeg = angleDeg;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }
}
