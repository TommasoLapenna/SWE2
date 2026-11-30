package rule;

import main.domain.model.attribute.ComponentType;
import main.domain.rule.InvertedIndexMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Indice invertito usato da RulesRegistry: a ogni tipo di componente associa i valori che dipendono da lui.
 * Qui i valori sono semplici stringhe, cosi' si prova solo la struttura dati e non le regole.
 */
class InvertedIndexMapTest {

    // da quali tipi di componente dipende ogni valore
    static final Map<String, Set<ComponentType>> KEYS = Map.of(
            "socket", Set.of(ComponentType.CPU, ComponentType.MOTHERBOARD),
            "cpu-count", Set.of(ComponentType.CPU),
            "gpu-length", Set.of(ComponentType.GPU, ComponentType.CASE));

    InvertedIndexMap<ComponentType, String> index;

    @BeforeEach
    void setUp() {
        // la classe e' astratta: basta una sottoclasse anonima vuota
        index = new InvertedIndexMap<>(ComponentType.class, KEYS::get) {};
    }

    @Test
    void aValueIsIndexedUnderEveryKeyItDependsOn() {
        index.add("socket");

        assertEquals(Set.of("socket"), index.lookup(Set.of(ComponentType.CPU)));
        assertEquals(Set.of("socket"), index.lookup(Set.of(ComponentType.MOTHERBOARD)));
        assertTrue(index.lookup(Set.of(ComponentType.GPU)).isEmpty());
    }

    @Test
    void lookupOnSeveralKeysReturnsEachValueOnlyOnce() {
        index.add("socket");   // sta sia sotto CPU sia sotto MOTHERBOARD

        assertEquals(1, index.lookup(Set.of(ComponentType.CPU, ComponentType.MOTHERBOARD)).size());
    }

    @Test
    void lookupKeepsTheInsertionOrder() {
        index.add("socket");
        index.add("cpu-count");

        assertEquals(List.of("socket", "cpu-count"), List.copyOf(index.lookup(Set.of(ComponentType.CPU))));
    }

    @Test
    void removeDeletesTheValueFromEveryKey() {
        index.add("socket");

        assertTrue(index.remove("socket"));
        assertTrue(index.lookup(Set.of(ComponentType.CPU, ComponentType.MOTHERBOARD)).isEmpty());
    }

    @Test
    void removingAValueThatWasNeverAddedReturnsFalse() {
        index.add("socket");

        assertFalse(index.remove("gpu-length"));
        assertEquals(Set.of("socket"), index.lookup(Set.of(ComponentType.CPU)));
    }

    @Test
    void keysWithoutValuesGiveAnEmptyResult() {
        // le chiavi sono pre-inizializzate nel costruttore: nessun null anche se l'indice e' vuoto
        assertTrue(index.lookup(Set.of(ComponentType.PERIPHERAL)).isEmpty());
        assertTrue(index.lookup(Set.of()).isEmpty());
    }
}
