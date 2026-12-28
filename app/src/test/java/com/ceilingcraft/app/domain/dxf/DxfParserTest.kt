package com.ceilingcraft.app.domain.dxf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DxfParserTest {

    @Test
    fun `detects binary DXF and DWG headers safely`() {
        val bin = DxfParser.parse("AutoCAD Binary DXF\r\n...")
        assertTrue(bin is DxfParseResult.BinaryOrDwg)

        val dwg = DxfParser.parse("AC1032 binary bytes")
        assertTrue(dwg is DxfParseResult.BinaryOrDwg)
    }

    @Test
    fun `parses L-shaped closed LWPOLYLINE with mm INSUNITS and tracks skipped entities`() {
        val sampleDxf = """
            0
            SECTION
            2
            HEADER
            9
            ${'$'}INSUNITS
            70
            4
            0
            ENDSEC
            0
            SECTION
            2
            ENTITIES
            0
            LWPOLYLINE
            8
            WALLS
            70
            1
            10
            0
            20
            0
            10
            6000
            20
            0
            10
            6000
            20
            2000
            10
            3000
            20
            2000
            10
            3000
            20
            4000
            10
            0
            20
            4000
            0
            TEXT
            8
            LABELS
            10
            1000
            20
            1000
            1
            Living Room
            0
            ENDSEC
            0
            EOF
        """.trimIndent()

        val result = DxfParser.parse(sampleDxf, "l_shape.dxf")
        assertTrue(result is DxfParseResult.Success)
        val doc = (result as DxfParseResult.Success).document

        assertEquals(DrawingUnit.MM, doc.detectedUnit)
        assertEquals(1, doc.entities.size)
        assertTrue(doc.entities.first() is DxfEntity.Polyline)
        val poly = doc.entities.first() as DxfEntity.Polyline
        assertTrue(poly.isClosed)
        assertEquals(6, poly.points.size)
        assertEquals(1, doc.skippedEntities["TEXT"])
        assertEquals(listOf("WALLS"), doc.layers)
    }

    @Test
    fun `parses curved bulge segment into multiple points`() {
        val curvedDxf = """
            0
            SECTION
            2
            ENTITIES
            0
            LWPOLYLINE
            8
            CURVED
            70
            1
            10
            0
            20
            0
            42
            0.5
            10
            4
            20
            0
            10
            4
            20
            3
            10
            0
            20
            3
            0
            ENDSEC
            0
            EOF
        """.trimIndent()

        val result = DxfParser.parse(curvedDxf, "curved_room.dxf")
        assertTrue(result is DxfParseResult.Success)
        val poly = (result as DxfParseResult.Success).document.entities.first() as DxfEntity.Polyline
        assertTrue("Expected tessellated curve points > 4", poly.points.size > 4)
    }
}
