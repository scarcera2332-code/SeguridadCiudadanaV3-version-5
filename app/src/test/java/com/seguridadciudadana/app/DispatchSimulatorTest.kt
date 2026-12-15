package com.seguridadciudadana.app

import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class DispatchSimulatorTest {
    @Test fun everyCategoryRoutesOnlyToItsCorrespondingEntities() {
        val expected = listOf(EntityKind.POLICE, EntityKind.MUNICIPALITY, EntityKind.HOSPITAL,
            EntityKind.POLICE, EntityKind.SECURITY, EntityKind.SUPPORT, EntityKind.MUNICIPALITY)
        AppConstants.CATEGORIES.zip(expected).forEach { (category, kind) ->
            val result = DispatchSimulator.simulate(category, -12.5933, -69.1891)
            assertEquals(kind, result.nearest.entity.kind)
            assertEquals(3, result.candidates.size)
            assertTrue(result.candidates.all { it.entity.kind == kind })
            assertTrue(result.candidates.zipWithNext().all { (a, b) -> a.kilometers <= b.kilometers })
            val minimum = DispatchSimulator.directory.filter { it.kind == kind }.minOf {
                DispatchSimulator.distanceKm(result.latitude, result.longitude, it.latitude, it.longitude)
            }
            assertEquals(minimum, result.nearest.kilometers, 0.000001)
        }
    }
    @Test fun destinationChangesWithReportCoordinates() {
        val hospitals = DispatchSimulator.directory.filter { it.kind == EntityKind.HOSPITAL }
        val a = hospitals.first()
        val b = hospitals.last()
        val first = DispatchSimulator.simulate("Tránsito / Accidente", a.latitude, a.longitude)
        val last = DispatchSimulator.simulate("Tránsito / Accidente", b.latitude, b.longitude)
        assertEquals(a, first.nearest.entity)
        assertEquals(b, last.nearest.entity)
        assertNotEquals(first.nearest.entity, last.nearest.entity)
        assertEquals(0.0, first.nearest.kilometers, 0.00001)
        assertTrue(last.message.contains("No se realizó ninguna comunicación real"))
    }
    @Test fun distanceUsesGeography() {
        assertEquals(111.195, DispatchSimulator.distanceKm(0.0, 0.0, 1.0, 0.0), 0.01)
    }
    @Test(expected = IllegalArgumentException::class)
    fun invalidLocationIsRejected() { DispatchSimulator.simulate("Otros", Double.NaN, 0.0) }
}
