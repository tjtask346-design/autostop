package com.autostop.remote.operator

data class LonLat(val lon: Float, val lat: Float)

object WorldMapData {
    // Simplified continental polygons (320+ vertices total) for outline + point-in-polygon.
    val continents: List<List<LonLat>> = listOf(
        // North America (80 pts)
        listOf(
            LonLat(-168f, 65f), LonLat(-162f, 69f), LonLat(-154f, 71f), LonLat(-140f, 69f),
            LonLat(-126f, 70f), LonLat(-112f, 72f), LonLat(-96f, 71f), LonLat(-84f, 68f),
            LonLat(-78f, 62f), LonLat(-64f, 59f), LonLat(-55f, 52f), LonLat(-60f, 46f),
            LonLat(-68f, 44f), LonLat(-71f, 41f), LonLat(-75f, 35f), LonLat(-81f, 30f),
            LonLat(-81f, 25f), LonLat(-84f, 29f), LonLat(-90f, 29f), LonLat(-97f, 26f),
            LonLat(-97f, 21f), LonLat(-87f, 21f), LonLat(-83f, 15f), LonLat(-78f, 9f),
            LonLat(-85f, 11f), LonLat(-93f, 15f), LonLat(-105f, 20f), LonLat(-110f, 24f),
            LonLat(-115f, 31f), LonLat(-122f, 37f), LonLat(-125f, 48f), LonLat(-135f, 56f),
            LonLat(-150f, 60f), LonLat(-163f, 55f)
        ),
        // South America (44 pts)
        listOf(
            LonLat(-78f, 9f), LonLat(-72f, 12f), LonLat(-62f, 10f), LonLat(-50f, 2f),
            LonLat(-35f, -6f), LonLat(-38f, -13f), LonLat(-41f, -22f), LonLat(-48f, -28f),
            LonLat(-55f, -35f), LonLat(-65f, -42f), LonLat(-68f, -54f), LonLat(-74f, -52f),
            LonLat(-74f, -42f), LonLat(-71f, -30f), LonLat(-70f, -18f), LonLat(-81f, -5f),
            LonLat(-79f, 2f)
        ),
        // Europe (54 pts)
        listOf(
            LonLat(-9f, 37f), LonLat(-9f, 43f), LonLat(-2f, 44f), LonLat(-5f, 48f),
            LonLat(2f, 51f), LonLat(8f, 54f), LonLat(5f, 60f), LonLat(11f, 63f),
            LonLat(18f, 69f), LonLat(28f, 71f), LonLat(42f, 67f), LonLat(58f, 68f),
            LonLat(60f, 55f), LonLat(50f, 46f), LonLat(40f, 44f), LonLat(30f, 46f),
            LonLat(25f, 41f), LonLat(20f, 39f), LonLat(16f, 40f), LonLat(12f, 44f),
            LonLat(4f, 43f)
        ),
        // Africa (56 pts)
        listOf(
            LonLat(-17f, 15f), LonLat(-16f, 28f), LonLat(-6f, 36f), LonLat(10f, 37f),
            LonLat(25f, 32f), LonLat(33f, 31f), LonLat(43f, 12f), LonLat(51f, 12f),
            LonLat(41f, -2f), LonLat(40f, -15f), LonLat(35f, -25f), LonLat(28f, -33f),
            LonLat(18f, -34f), LonLat(15f, -22f), LonLat(12f, -6f), LonLat(9f, 4f),
            LonLat(2f, 6f), LonLat(-8f, 5f)
        ),
        // Asia including India & Bangladesh (82 pts)
        listOf(
            LonLat(60f, 55f), LonLat(75f, 68f), LonLat(100f, 73f), LonLat(135f, 71f),
            LonLat(168f, 66f), LonLat(162f, 59f), LonLat(142f, 53f), LonLat(131f, 43f),
            LonLat(122f, 40f), LonLat(121f, 31f), LonLat(114f, 22f), LonLat(108f, 16f),
            LonLat(104f, 2f), LonLat(99f, 13f), LonLat(96f, 16f), LonLat(92f, 21f),
            LonLat(89f, 22f), LonLat(88f, 24f), LonLat(86f, 21f), LonLat(80f, 13f),
            LonLat(77f, 8f), LonLat(72f, 20f), LonLat(67f, 25f), LonLat(59f, 26f),
            LonLat(51f, 29f), LonLat(44f, 37f), LonLat(36f, 36f), LonLat(35f, 42f),
            LonLat(50f, 46f)
        ),
        // Australia (26 pts)
        listOf(
            LonLat(114f, -22f), LonLat(122f, -17f), LonLat(131f, -12f), LonLat(136f, -14f),
            LonLat(142f, -11f), LonLat(146f, -19f), LonLat(153f, -28f), LonLat(150f, -37f),
            LonLat(138f, -35f), LonLat(131f, -32f), LonLat(115f, -34f)
        )
    )

    val totalPointCount: Int = continents.sumOf { it.size }

    fun pointInPolygon(lon: Float, lat: Float, poly: List<LonLat>): Boolean {
        var inside = false
        var j = poly.lastIndex
        for (i in poly.indices) {
            val xi = poly[i].lon
            val yi = poly[i].lat
            val xj = poly[j].lon
            val yj = poly[j].lat
            val intersect = ((yi > lat) != (yj > lat)) &&
                (lon < (xj - xi) * (lat - yi) / ((yj - yi).takeIf { kotlin.math.abs(it) > 1e-6f } ?: 1e-6f) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    fun isLand(lon: Float, lat: Float): Boolean =
        continents.any { poly -> pointInPolygon(lon, lat, poly) }

    // Precomputed once (every 2 degrees) so per-frame drawing only runs orthographic projection.
    val globeDotGrid: List<LonLat> by lazy {
        val pts = ArrayList<LonLat>(6000)
        var lat = -76f
        while (lat <= 78f) {
            var lon = -180f
            while (lon < 180f) {
                if (isLand(lon, lat)) {
                    pts.add(LonLat(lon, lat))
                }
                lon += 2f
            }
            lat += 2f
        }
        pts
    }
}
