package eu.isygoit.service;

import eu.isygoit.dto.data.DashboardKpiDefinitionDto;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardKpiCatalogTest {

    @Test
    void everyPublishedDashboardMetricHasDefinitionAndProvenance() {
        List<List<DashboardKpiDefinitionDto>> catalogs = List.of(
                DashboardKpiCatalog.executiveOverview(),
                DashboardKpiCatalog.academic(),
                DashboardKpiCatalog.enrollment(),
                DashboardKpiCatalog.finance(),
                DashboardKpiCatalog.staff(),
                DashboardKpiCatalog.operations(),
                DashboardKpiCatalog.geography(
                        "edyra.pilot.dashboard.kpi.metric.studentsByLocation",
                        "management",
                        "StudentRepository.findLocationCountsByTenant",
                        "Tenant students with a location",
                        "Missing locations")
        );

        for (List<DashboardKpiDefinitionDto> catalog : catalogs) {
            assertFalse(catalog.isEmpty());
            for (DashboardKpiDefinitionDto definition : catalog) {
                assertNotNull(definition.getMetricLabelKey());
                assertNotNull(definition.getFormula());
                assertNotNull(definition.getPopulation());
                assertNotNull(definition.getExclusions());
                assertNotNull(definition.getUnitKey());
                assertNotNull(definition.getOwnerKey());
                assertNotNull(definition.getSource());
                assertNotNull(definition.getPeriodRuleKey());
                assertTrue(Set.of("SNAPSHOT", "PERIOD", "COHORT", "FORECAST")
                        .contains(definition.getMeasurementType()));
                assertTrue("edyra.pilot.dashboard.kpi.validation.pending"
                        .equals(definition.getValidationStatusKey()));
            }
        }
    }
}
