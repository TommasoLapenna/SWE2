package rule;

import main.domain.rule.Severity;
import main.domain.rule.Violation;
import main.domain.rule.ViolationList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Elenco delle violazioni attive: una LinkedHashMap indicizzata dal nome della regola. */
class ViolationListTest {

    ViolationList list;

    @BeforeEach
    void setUp() {
        list = new ViolationList();
    }

    private static Violation newViolation(String rule, Severity severity, String message) {
        return new Violation(rule, severity, message, Map.of());
    }

    @Test
    void aNewViolationOfTheSameRuleReplacesTheOldOne() {
        list.add(newViolation("SOCKET-MISMATCH", Severity.ERROR, "prima"));
        list.add(newViolation("SOCKET-MISMATCH", Severity.ERROR, "dopo"));

        assertEquals(1, list.violations().size());
        assertEquals("dopo", list.violations().getFirst().message());
    }

    @Test
    void clearRemovesOnlyThatRule() {
        list.add(newViolation("SOCKET-MISMATCH", Severity.ERROR, "a"));
        list.add(newViolation("MISSING-RAM", Severity.ERROR, "b"));

        list.clear("SOCKET-MISMATCH");

        assertEquals(List.of("MISSING-RAM"), list.violations().stream().map(Violation::rule).toList());
    }

    @Test
    void violationsKeepTheInsertionOrder() {
        list.add(newViolation("B", Severity.ERROR, ""));
        list.add(newViolation("A", Severity.WARNING, ""));
        list.add(newViolation("C", Severity.MESSAGE, ""));

        assertEquals(List.of("B", "A", "C"), list.violations().stream().map(Violation::rule).toList());
    }

    @Test
    void containsErrorAndContainsWarningLookOnlyAtTheSeverity() {
        list.add(newViolation("NO-SSD", Severity.MESSAGE, ""));
        assertFalse(list.containsError());
        assertFalse(list.containsWarning());

        list.add(newViolation("LOW-HEADROOM", Severity.WARNING, ""));
        assertTrue(list.containsWarning());
        assertFalse(list.containsError());

        list.add(newViolation("SOCKET-MISMATCH", Severity.ERROR, ""));
        assertTrue(list.containsError());
    }

    @Test
    void theReturnedListIsACopy() {
        list.add(newViolation("SOCKET-MISMATCH", Severity.ERROR, ""));

        list.violations().clear();   // modificare la copia non tocca l'elenco interno

        assertEquals(1, list.violations().size());
    }
}
