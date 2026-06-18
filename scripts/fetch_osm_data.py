"""
从 OpenStreetMap 获取西安石油大学鄠邑校区的建筑和道路数据
输出为 JSON 格式，供 Three.js 3D 场景使用
"""
import overpy
import json
import math
import time

# 校园中心坐标 (东门附近)
CENTER_LAT = 34.1035
CENTER_LON = 108.6589

# 查询范围 (约1.5km x 1.5km)
BBOX_SOUTH = 34.095
BBOX_NORTH = 34.112
BBOX_WEST = 108.648
BBOX_EAST = 108.672

# Overpass 查询
BUILDING_QUERY = f"""
[out:json][timeout:60];
(
  way["building"]({BBOX_SOUTH},{BBOX_WEST},{BBOX_NORTH},{BBOX_EAST});
);
out body;
>;
out skel qt;
"""

ROAD_QUERY = f"""
[out:json][timeout:60];
(
  way["highway"]({BBOX_SOUTH},{BBOX_WEST},{BBOX_NORTH},{BBOX_EAST});
);
out body;
>;
out skel qt;
"""


def latlon_to_xy(lat, lon):
    """将经纬度转换为以校园中心为原点的XY坐标(米)"""
    R = 6371000
    lat_m = R * math.pi / 180
    lon_m = R * math.cos(math.radians(CENTER_LAT)) * math.pi / 180
    x = (lon - CENTER_LON) * lon_m
    y = (lat - CENTER_LAT) * lat_m
    return x, y


def try_fetch(api, query, retries=3):
    for i in range(retries):
        try:
            return api.query(query)
        except Exception as e:
            print(f"    重试 {i+1}/{retries}: {e}")
            time.sleep(5 * (i + 1))
    return None


def fetch_osm_data():
    endpoints = [
        "https://overpass.kumi.systems/api/interpreter",
        "https://lz4.overpass-api.de/api/interpreter",
        "https://z.overpass-api.de/api/interpreter",
        "https://overpass.openstreetmap.fr/api/interpreter",
        "https://overpass.osm.ch/api/interpreter",
    ]

    building_result = None
    road_result = None

    for endpoint in endpoints:
        print(f"尝试端点: {endpoint}")
        try:
            api = overpy.Overpass(url=endpoint)

            print("  正在获取建筑数据...")
            building_result = try_fetch(api, BUILDING_QUERY)
            if building_result:
                print(f"  建筑数据获取成功! ways={len(building_result.ways)}")

            print("  正在获取道路数据...")
            road_result = try_fetch(api, ROAD_QUERY)
            if road_result:
                print(f"  道路数据获取成功! ways={len(road_result.ways)}")

            if building_result or road_result:
                break
        except Exception as e:
            print(f"  端点失败: {e}")
            continue

    # 构建节点字典
    def build_node_dict(result):
        nodes = {}
        if result:
            for node in result.nodes:
                nodes[node.id] = (float(node.lat), float(node.lon))
        return nodes

    building_nodes = build_node_dict(building_result)
    road_nodes = build_node_dict(road_result)

    # 处理建筑
    buildings = []
    if building_result:
        for way in building_result.ways:
            tags = way.tags
            name = tags.get("name", "")
            building_type = tags.get("building", "yes")
            height_str = tags.get("height", "")
            levels = int(tags.get("building:levels", "0")) if tags.get("building:levels", "").isdigit() else 0

            if height_str and height_str.replace(".", "").isdigit():
                height = float(height_str)
            elif levels > 0:
                height = levels * 3.5
            else:
                height_map = {
                    "dormitory": 21, "residential": 18, "university": 15,
                    "school": 12, "canteen": 8, "restaurant": 6,
                    "library": 20, "stadium": 15, "sports_centre": 12,
                    "gate": 8, "roof": 4, "garage": 4, "shed": 3, "service": 5,
                }
                height = height_map.get(building_type, 8)

            coords = []
            for node in way.nodes:
                if node.id in building_nodes:
                    lat, lon = building_nodes[node.id]
                    x, y = latlon_to_xy(lat, lon)
                    coords.append([round(x, 1), round(y, 1)])

            if len(coords) < 3:
                continue

            xs = [c[0] for c in coords]
            ys = [c[1] for c in coords]
            min_x, max_x = min(xs), max(xs)
            min_y, max_y = min(ys), max(ys)
            center_x = (min_x + max_x) / 2
            center_y = (min_y + max_y) / 2
            width = max_x - min_x
            depth = max_y - min_y

            type_map = {
                "dormitory": "DORMITORY", "residential": "DORMITORY",
                "university": "TEACHING", "school": "TEACHING",
                "library": "LIBRARY", "stadium": "STADIUM",
                "sports_centre": "STADIUM", "canteen": "CAFETERIA",
                "restaurant": "CAFETERIA", "commercial": "LAB",
                "gate": "GATE", "roof": "ROOF",
                "garage": "SERVICE", "shed": "SERVICE", "service": "SERVICE",
            }
            mapped_type = type_map.get(building_type, "BUILDING")

            if name:
                if "食堂" in name or "餐厅" in name:
                    mapped_type = "CAFETERIA"
                elif "宿舍" in name or "公寓" in name:
                    mapped_type = "DORMITORY"
                elif "教学" in name or "楼" in name:
                    mapped_type = "TEACHING"
                elif "图书" in name:
                    mapped_type = "LIBRARY"
                elif "实验" in name or "石油" in name:
                    mapped_type = "LAB"
                elif "体育" in name or "运动" in name:
                    mapped_type = "STADIUM"
                elif "门" in name:
                    mapped_type = "GATE"
                elif "广场" in name:
                    mapped_type = "SQUARE"

            buildings.append({
                "name": name or f"{mapped_type}_{len(buildings)+1}",
                "type": mapped_type,
                "x": round(center_x, 1),
                "z": round(center_y, 1),
                "w": round(width, 1),
                "h": round(height, 1),
                "d": round(depth, 1),
                "footprint": coords,
                "osmType": building_type,
                "levels": levels,
            })

    # 处理道路
    roads = []
    if road_result:
        for way in road_result.ways:
            tags = way.tags
            name = tags.get("name", "")
            highway = tags.get("highway", "")

            road_type = "SECONDARY_PATH"
            if highway in ("primary", "secondary", "tertiary"):
                road_type = "MAIN_PATH"
            elif highway in ("footway", "path", "pedestrian", "steps"):
                road_type = "FOOTPATH"
            elif highway in ("service", "track"):
                road_type = "SERVICE_ROAD"

            coords = []
            for node in way.nodes:
                if node.id in road_nodes:
                    lat, lon = road_nodes[node.id]
                    x, y = latlon_to_xy(lat, lon)
                    coords.append([round(x, 1), round(y, 1)])

            if len(coords) < 2:
                continue

            width_map = {
                "primary": 12, "secondary": 10, "tertiary": 8,
                "residential": 7, "service": 5, "footway": 2,
                "path": 2, "pedestrian": 4, "steps": 2, "track": 4,
            }

            roads.append({
                "name": name or f"road_{len(roads)+1}",
                "roadType": road_type,
                "width": width_map.get(highway, 4),
                "points": coords,
                "highway": highway,
            })

    result = {
        "campusName": "西安石油大学鄠邑校区",
        "center": {"latitude": CENTER_LAT, "longitude": CENTER_LON},
        "buildings": buildings,
        "roads": roads,
        "stats": {"buildingCount": len(buildings), "roadCount": len(roads)},
    }

    output_path = r"d:\校园智能配送系统\campus-delivery-frontend\src\data\campus-osm.json"
    with open(output_path, "w", encoding="utf-8") as f:
        json.dump(result, f, ensure_ascii=False, indent=2)

    print(f"\n完成! 共获取 {len(buildings)} 栋建筑, {len(roads)} 条道路")
    print(f"输出文件: {output_path}")

    print("\n=== 建筑列表 ===")
    for b in buildings:
        print(f"  {b['type']:12s} {b['name']:20s} 位置({b['x']:7.1f},{b['z']:7.1f}) 尺寸({b['w']:.0f}x{b['d']:.0f}x{b['h']:.0f}m)")


if __name__ == "__main__":
    fetch_osm_data()
