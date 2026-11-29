package rule;

import main.application.DefaultRules;
import main.domain.model.attribute.ComponentType;
import main.domain.rule.BuildRule;
import main.domain.rule.RulesRegistry;
import main.domain.rule.Severity;
import main.domain.rule.specification.PredicateSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Registro delle regole: mappa per nome (LinkedHashMap) piu' indice invertito per tipo di componente. */
class RulesRegistryTest {

    RulesRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new RulesRegistry();
    }

    /** Regola sempre soddisfatta che dipende dai tipi indicati: serve solo la struttura, non la logica. */
    private static BuildRule newRule(String name, Set<ComponentType> deps) {
        return new BuildRule(1, name, new PredicateSpecification(b -> true, deps), Severity.ERROR, "test");
    }

    @Test
    void anAddedRuleCanBeFoundByNameAndByComponent() {
        BuildRule socket = newRule("SOCKET", Set.of(ComponentType.CPU, ComponentType.MOTHERBOARD));

        registry.add(socket);

        assertSame(socket, registry.get("SOCKET"));
        assertEquals(Set.of(socket), registry.lookup(Set.of(ComponentType.MOTHERBOARD)));
    }

    @Test
    void aRuleWithADuplicateNameIsRejected() {
        registry.add(newRule("SOCKET", Set.of(ComponentType.CPU)));

        assertThrows(IllegalArgumentException.class, () -> registry.add(newRule("SOCKET", Set.of(ComponentType.GPU))));
        assertTrue(registry.lookup(Set.of(ComponentType.GPU)).isEmpty());   // nessuna regola "fantasma" nell'indice
    }

    @Test
    void askingForAMissingRuleThrows() {
        assertThrows(IllegalArgumentException.class, () -> registry.get("NON-ESISTE"));
    }

    @Test
    void removeDeletesTheRuleByNameAndFromTheIndex() {
        BuildRule socket = newRule("SOCKET", Set.of(ComponentType.CPU));
        registry.add(socket);

        assertTrue(registry.remove(socket));
        assertTrue(registry.rules().isEmpty());
        assertTrue(registry.lookup(Set.of(ComponentType.CPU)).isEmpty());
        assertFalse(registry.remove(socket));   // la seconda volta non c'e' piu'
    }

    @Test
    void lookupReturnsOnlyTheRulesOfTheChangedComponent() {
        BuildRule cpu = newRule("CPU-ONLY", Set.of(ComponentType.CPU));
        BuildRule gpu = newRule("GPU-ONLY", Set.of(ComponentType.GPU));
        BuildRule all = newRule("TOTAL-WATTAGE", EnumSet.allOf(ComponentType.class));
        registry.add(cpu);
        registry.add(gpu);
        registry.add(all);

        assertEquals(Set.of(cpu, all), registry.lookup(Set.of(ComponentType.CPU)));
    }

    @Test
    void theDefaultRulesAreFortyAndAddingACpuChecksOnlyTwelveOfThem() {
        DefaultRules.create().forEach(registry::add);   // nomi duplicati farebbero lanciare un'eccezione

        assertEquals(40, registry.rules().size());
        assertEquals(12, registry.lookup(Set.of(ComponentType.CPU)).size());   // il valore citato nella relazione
    }
}
