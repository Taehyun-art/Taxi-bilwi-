package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.BilwiLandmark
import com.example.model.LocationPoint

@Composable
fun BilwiMapCanvas(
    locationHistory: List<LocationPoint>,
    originLandmark: BilwiLandmark,
    destLandmark: BilwiLandmark,
    isTracking: Boolean,
    modifier: Modifier = Modifier
) {
    // Coordinate bounds for Bilwi map rendering
    val minLat = 14.0150
    val maxLat = 14.0600
    val minLng = -83.4000
    val maxLng = -83.3700

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Helper to project lat/lng to canvas pixels
            fun project(lat: Double, lng: Double): Offset {
                val x = ((lng - minLng) / (maxLng - minLng) * width).toFloat()
                // Invert Y because canvas Y grows downwards while Lat grows upwards
                val y = ((maxLat - lat) / (maxLat - minLat) * height).toFloat()
                return Offset(x, y)
            }

            // 1. Draw Caribbean Sea Coastline (East of Bilwi)
            val seaPath = Path().apply {
                val p1 = project(14.0600, -83.3750)
                val p2 = project(14.0450, -83.3740)
                val p3 = project(14.0320, -83.3730) // Muelle area
                val p4 = project(14.0150, -83.3710)

                moveTo(width, 0f)
                lineTo(p1.x, p1.y)
                quadraticTo(p2.x, p2.y, p3.x, p3.y)
                quadraticTo(p3.x + 20f, p3.y + 20f, p4.x, p4.y)
                lineTo(width, height)
                close()
            }
            drawPath(path = seaPath, color = Color(0xFF0284C7).copy(alpha = 0.35f))

            // 2. Draw Major Streets of Bilwi
            val roadColor = Color(0xFF334155)
            val mainRoadColor = Color(0xFF475569)

            // Carretera Principal (Entrada Bilwi -> Aeropuerto)
            val r1Start = project(14.0580, -83.3950)
            val r1Mid = project(14.0456, -83.3881) // Aeropuerto
            val r1End = project(14.0385, -83.3822)  // Parque Central
            drawLine(mainRoadColor, r1Start, r1Mid, strokeWidth = 8f, cap = StrokeCap.Round)
            drawLine(mainRoadColor, r1Mid, r1End, strokeWidth = 8f, cap = StrokeCap.Round)

            // Calle Muelle (Parque -> Mercado -> Muelle)
            val r2End = project(14.0321, -83.3761) // Muelle
            drawLine(mainRoadColor, r1End, r2End, strokeWidth = 8f, cap = StrokeCap.Round)

            // Calle Hospital / URACCAN (Norte)
            val r3Hospital = project(14.0410, -83.3895)
            val r3Uraccan = project(14.0532, -83.3790)
            drawLine(roadColor, r1End, r3Hospital, strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(roadColor, r1Mid, r3Uraccan, strokeWidth = 5f, cap = StrokeCap.Round)

            // Grid streets in Central neighborhood
            val pParque = r1End
            drawLine(roadColor, Offset(pParque.x - 80f, pParque.y), Offset(pParque.x + 80f, pParque.y), strokeWidth = 4f)
            drawLine(roadColor, Offset(pParque.x, pParque.y - 80f), Offset(pParque.x, pParque.y + 80f), strokeWidth = 4f)

            // 3. Draw Planned Route (Dashed line from Origin to Destination)
            val originPos = project(originLandmark.latitude, originLandmark.longitude)
            val destPos = project(destLandmark.latitude, destLandmark.longitude)

            val dashPath = Path().apply {
                moveTo(originPos.x, originPos.y)
                lineTo(destPos.x, destPos.y)
            }
            drawPath(
                path = dashPath,
                color = Color(0xFF0EA5E9),
                style = Stroke(
                    width = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )
            )

            // 4. Draw GPS Location Breadcrumb Trail
            if (locationHistory.isNotEmpty()) {
                val gpsPath = Path().apply {
                    val first = project(locationHistory.first().latitude, locationHistory.first().longitude)
                    moveTo(first.x, first.y)
                    for (i in 1 until locationHistory.size) {
                        val pt = project(locationHistory[i].latitude, locationHistory[i].longitude)
                        lineTo(pt.x, pt.y)
                    }
                }
                drawPath(
                    path = gpsPath,
                    color = Color(0xFFF59E0B),
                    style = Stroke(
                        width = 8f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // 5. Draw Landmark Pins
            // Origin Marker (Green Pin)
            drawCircle(Color(0xFF10B981), radius = 14f, center = originPos)
            drawCircle(Color.White, radius = 6f, center = originPos)

            // Destination Marker (Red Pin)
            drawCircle(Color(0xFFEF4444), radius = 14f, center = destPos)
            drawCircle(Color.White, radius = 6f, center = destPos)

            // Current Taxi Location (Yellow Pulsing Car Pin)
            val currentPt = locationHistory.lastOrNull()
            val taxiPos = if (currentPt != null) {
                project(currentPt.latitude, currentPt.longitude)
            } else originPos

            // Outer pulse circle
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.35f), radius = 24f, center = taxiPos)
            drawCircle(Color(0xFFF59E0B), radius = 16f, center = taxiPos)
            drawCircle(Color.Black, radius = 8f, center = taxiPos)
        }

        // Map Watermark Overlay
        Box(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopStart)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "📍 Mapa GPS Bilwi - Puerto Cabezas",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }

        if (isTracking) {
            Box(
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopEnd)
                    .background(Color(0xFF10B981), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "• RASTREANDO GPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}
