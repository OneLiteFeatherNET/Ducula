package net.onelitefeather.ducula.region.type;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RegionTypeTest {

    @Test
    void testInvalidProtocolId() {
        assertNull(RegionType.byProtocolId("helix"), "Region type should be null for invalid protocol id");
    }

    @ParameterizedTest(name = "Test protocol conversation for {0}")
    @ValueSource(strings = {"point", "cuboid"})
    void testByProtocolId(String protocolId) {
        RegionType regionType = RegionType.byProtocolId(protocolId);
        assertNotNull(regionType, "Region type should not be null for protocol id: " + protocolId);
        assertEquals(protocolId, regionType.protocolId, "Protocol id should match the expected value");
    }

    @Test
    void testByShapeType() {
        assertEquals(RegionType.CUBOID, RegionType.byShapeType((byte) 0x01));
        assertEquals(RegionType.POINT, RegionType.byShapeType((byte) 0x05));
        assertNull(RegionType.byShapeType((byte) 0x99));
    }
}
