package rule;

import main.domain.model.attribute.ComponentType;
import main.domain.model.attribute.MemoryGen;
import main.domain.model.attribute.Socket;
import main.domain.model.component.Component;
import main.domain.model.component.Cpu;
import main.domain.rule.Severity;
import main.domain.rule.Violation;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Testo delle violazioni: i placeholder {TIPO} vengono sostituiti con i nomi dei componenti coinvolti. */
class ViolationTest {

    private static Cpu newCpu(String model) {
        return new Cpu(1, "AMD", model, 299.0, 105, Socket.AM5, 8, 16, 4.5, Set.of(MemoryGen.DDR5), true, false);
    }

    @Test
    void severalComponentsOfTheSameTypeAreJoinedWithAComma() {
        Violation v = new Violation("TOO-MANY-CPUS", Severity.ERROR, "Trovate: {CPU}",
                Map.of(ComponentType.CPU, List.of(newCpu("Ryzen 5"), newCpu("Ryzen 7"))));

        assertEquals("Trovate: AMD Ryzen 5, AMD Ryzen 7", v.getMessage());
    }

    @Test
    void aTypeWithNoComponentsIsWrittenAsNone() {
        Violation v = new Violation("SOCKET-MISMATCH", Severity.ERROR, "CPU {CPU}, scheda {MOTHERBOARD}",
                Map.of(ComponentType.CPU, List.of(newCpu("Ryzen 7")), ComponentType.MOTHERBOARD, List.of()));

        assertEquals("CPU AMD Ryzen 7, scheda none", v.getMessage());
    }

    @Test
    void theInvolvedComponentsCannotBeChangedAfterCreation() {
        Map<ComponentType, List<Component>> involved = new HashMap<>();
        involved.put(ComponentType.CPU, List.of(newCpu("Ryzen 7")));
        Violation v = new Violation("TEST", Severity.ERROR, "{CPU}", involved);

        involved.clear();   // la violazione ha una copia sua

        assertEquals("AMD Ryzen 7", v.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> v.involvedComponents().clear());
    }
}
