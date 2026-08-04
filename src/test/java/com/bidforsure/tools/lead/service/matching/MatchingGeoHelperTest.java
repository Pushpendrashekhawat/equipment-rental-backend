package com.bidforsure.tools.lead.service.matching;

import com.bidforsure.tools.lead.config.MatchingProperties;
import com.bidforsure.tools.lead.config.MatchingRulesLoader;
import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.settings.models.Address;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchingGeoHelperTest {

    private MatchingGeoHelper helper;

    @BeforeEach
    void setUp() {
        MatchingProperties props = new MatchingProperties();
        props.setRulesResource("classpath:matching-rules.json");
        MatchingRulesLoader loader = new MatchingRulesLoader(props, new DefaultResourceLoader(), new ObjectMapper());
        loader.load();
        helper = new MatchingGeoHelper(loader);
    }

    @Test
    void classifiesPincodeCityStateBorderAndNational() {
        Address jobsite = address("Hisar", "Haryana", "125001");
        assertEquals(GeoRing.PINCODE, helper.classifyRing(jobsite, address("Hisar", "Haryana", "125001")));
        assertEquals(GeoRing.CITY, helper.classifyRing(jobsite, address("Hisar", "Haryana", "125002")));
        assertEquals(GeoRing.STATE, helper.classifyRing(jobsite, address("Rohtak", "Haryana", "124001")));
        assertEquals(GeoRing.BORDER_STATES, helper.classifyRing(jobsite, address("Jaipur", "Rajasthan", "302001")));
        assertEquals(GeoRing.NATIONAL, helper.classifyRing(jobsite, address("Shirpur", "Maharashtra", "425405")));
    }

    @Test
    void cityRingRequiresSameState() {
        Address jobsite = address("Springfield", "Illinois", "62701");
        assertEquals(GeoRing.NATIONAL, helper.classifyRing(jobsite, address("Springfield", "Missouri", "65801")));
    }

    @Test
    void normalizesStateAliases() {
        assertEquals("delhi", helper.normalizeState("DL"));
        assertEquals("uttar pradesh", helper.normalizeState("U.P."));
        assertEquals("haryana", helper.normalizeState("Haryana"));
    }

    @Test
    void prefersEquipmentLocationOverRegistered() {
        Address equipment = address("Noida", "Uttar Pradesh", "201301");
        Address registered = address("Delhi", "Delhi", "110001");
        assertEquals(equipment, helper.resolveSupplierLocation(equipment, registered));
        assertEquals(registered, helper.resolveSupplierLocation(null, registered));
    }

    @Test
    void capacityUsesProductMinMaxOnly() {
        Product product = productNamed("Mini Excavator");
        product.setMinCapacity(1.0);
        product.setMaxCapacity(8.0);
        product.setCapacityUnit(CapacityUnit.TON);

        assertTrue(helper.matchesCapacityRange(product, master("Any", "X", 5.0, CapacityUnit.TON)));
        assertFalse(helper.matchesCapacityRange(product, master("Any", "Y", 20.0, CapacityUnit.TON)));
        assertTrue(helper.borderStatesFor("Haryana").contains("delhi"));
    }

    private Address address(String city, String state, String pincode) {
        Address a = new Address();
        a.setAddressLine("x");
        a.setCity(city);
        a.setState(state);
        a.setPincode(pincode);
        return a;
    }

    private Product productNamed(String name) {
        Product p = new Product();
        p.setName(name);
        return p;
    }

    private MasterEquipment master(String brand, String model, double capacity, CapacityUnit unit) {
        MasterEquipment me = new MasterEquipment();
        me.setBrand(brand);
        me.setModel(model);
        me.setCapacity(capacity);
        me.setUnit(unit);
        return me;
    }
}
