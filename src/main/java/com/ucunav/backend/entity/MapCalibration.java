package com.ucunav.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Maps to `map_calibration` — the single row (id always 1) holding the
 * 3 GPS-to-map reference points used for the affine transform on mobile.
 */
@Entity
@Table(name = "map_calibration")
public class MapCalibration {

    @Id
    private Integer id = 1;

    @Column(name = "ref1_lat", nullable = false) private BigDecimal ref1Lat;
    @Column(name = "ref1_lon", nullable = false) private BigDecimal ref1Lon;
    @Column(name = "ref1_map_x", nullable = false) private BigDecimal ref1MapX;
    @Column(name = "ref1_map_y", nullable = false) private BigDecimal ref1MapY;

    @Column(name = "ref2_lat", nullable = false) private BigDecimal ref2Lat;
    @Column(name = "ref2_lon", nullable = false) private BigDecimal ref2Lon;
    @Column(name = "ref2_map_x", nullable = false) private BigDecimal ref2MapX;
    @Column(name = "ref2_map_y", nullable = false) private BigDecimal ref2MapY;

    @Column(name = "ref3_lat", nullable = false) private BigDecimal ref3Lat;
    @Column(name = "ref3_lon", nullable = false) private BigDecimal ref3Lon;
    @Column(name = "ref3_map_x", nullable = false) private BigDecimal ref3MapX;
    @Column(name = "ref3_map_y", nullable = false) private BigDecimal ref3MapY;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public MapCalibration() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public BigDecimal getRef1Lat() { return ref1Lat; }
    public void setRef1Lat(BigDecimal v) { this.ref1Lat = v; }
    public BigDecimal getRef1Lon() { return ref1Lon; }
    public void setRef1Lon(BigDecimal v) { this.ref1Lon = v; }
    public BigDecimal getRef1MapX() { return ref1MapX; }
    public void setRef1MapX(BigDecimal v) { this.ref1MapX = v; }
    public BigDecimal getRef1MapY() { return ref1MapY; }
    public void setRef1MapY(BigDecimal v) { this.ref1MapY = v; }

    public BigDecimal getRef2Lat() { return ref2Lat; }
    public void setRef2Lat(BigDecimal v) { this.ref2Lat = v; }
    public BigDecimal getRef2Lon() { return ref2Lon; }
    public void setRef2Lon(BigDecimal v) { this.ref2Lon = v; }
    public BigDecimal getRef2MapX() { return ref2MapX; }
    public void setRef2MapX(BigDecimal v) { this.ref2MapX = v; }
    public BigDecimal getRef2MapY() { return ref2MapY; }
    public void setRef2MapY(BigDecimal v) { this.ref2MapY = v; }

    public BigDecimal getRef3Lat() { return ref3Lat; }
    public void setRef3Lat(BigDecimal v) { this.ref3Lat = v; }
    public BigDecimal getRef3Lon() { return ref3Lon; }
    public void setRef3Lon(BigDecimal v) { this.ref3Lon = v; }
    public BigDecimal getRef3MapX() { return ref3MapX; }
    public void setRef3MapX(BigDecimal v) { this.ref3MapX = v; }
    public BigDecimal getRef3MapY() { return ref3MapY; }
    public void setRef3MapY(BigDecimal v) { this.ref3MapY = v; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
