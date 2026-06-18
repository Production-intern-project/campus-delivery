package com.campus.delivery.algorithm.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 二维坐标点 (3D 场景中的俯视坐标，单位: 米)
 * <p>
 * 约定：positionX 为东向，positionZ 为北向 (Three.js Y-up 坐标系地面平面)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoPoint {

    private double x;
    private double z;

    /** 两点间欧氏距离 (米) */
    public double distance(GeoPoint other) {
        double dx = this.x - other.x;
        double dz = this.z - other.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static GeoPoint of(double x, double z) {
        return new GeoPoint(x, z);
    }
}
