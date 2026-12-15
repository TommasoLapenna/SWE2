package main.domain.model.component;

import main.domain.model.attribute.ComponentType;
import main.domain.model.attribute.FormFactor;
import main.domain.model.attribute.PsuFormFactor;

import java.util.Set;

public record Case(
        int id, String brand, String model, double price, int powerDrawWatts,
        FormFactor maxFormFactor,
        PsuFormFactor maxSupportedPsuForms,
        int maxGpuLengthMm,
        int maxCoolerHeightMm,
        int expansionSlots,
        int driveBays,                      // bays for SATA drives (2.5" / 3.5")
        Integer maxSupportedRadiatorsMm
    ) implements Component {
    @Override
    public ComponentType type() { return ComponentType.CASE; }
}