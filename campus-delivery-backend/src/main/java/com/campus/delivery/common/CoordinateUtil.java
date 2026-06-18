package com.campus.delivery.common;

/**
 * 坐标转换工具
 * <p>
 * WGS84 经纬度 ↔ 校园3D场景坐标 (米)
 * 以校园中心 (34.1123°N, 108.6101°E) 为原点
 * <p>
 * 转换公式:
 *   x = (lng - centerLng) * 111320 * cos(centerLat)
 *   z = -(lat - centerLat) * 110540
 * (z取负是因为3D坐标系z轴朝南为负，纬度增大朝北为正)
 */
public class CoordinateUtil {

    /** 校园中心纬度 */
    public static final double CENTER_LAT = 34.1123;
    /** 校园中心经度 */
    public static final double CENTER_LNG = 108.6101;

    /** 纬度1度约等于 110540 米 */
    private static final double METERS_PER_DEGREE_LAT = 110540.0;
    /** 经度1度在中心纬度处约等于 111320 * cos(lat) 米 */
    private static final double METERS_PER_DEGREE_LNG = 111320.0 * Math.cos(Math.toRadians(CENTER_LAT));

    /**
     * WGS84 经纬度 → 3D场景坐标
     *
     * @param latitude  纬度
     * @param longitude 经度
     * @return [x, z] 3D场景坐标 (米)
     */
    public static double[] toSceneCoord(double latitude, double longitude) {
        double x = (longitude - CENTER_LNG) * METERS_PER_DEGREE_LNG;
        double z = -(latitude - CENTER_LAT) * METERS_PER_DEGREE_LAT;
        return new double[]{x, z};
    }

    /**
     * 3D场景坐标 → WGS84 经纬度
     *
     * @param x 3D场景X坐标 (米)
     * @param z 3D场景Z坐标 (米)
     * @return [latitude, longitude]
     */
    public static double[] toWgs84(double x, double z) {
        double longitude = x / METERS_PER_DEGREE_LNG + CENTER_LNG;
        double latitude = -z / METERS_PER_DEGREE_LAT + CENTER_LAT;
        return new double[]{latitude, longitude};
    }

    /**
     * 计算两个经纬度点之间的距离 (米)
     */
    public static double distance(double lat1, double lng1, double lat2, double lng2) {
        double[] p1 = toSceneCoord(lat1, lng1);
        double[] p2 = toSceneCoord(lat2, lng2);
        double dx = p1[0] - p2[0];
        double dz = p1[1] - p2[1];
        return Math.sqrt(dx * dx + dz * dz);
    }
}
