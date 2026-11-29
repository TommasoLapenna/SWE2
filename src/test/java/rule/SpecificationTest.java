package rule;

import main.domain.model.PcBuilder;
import main.domain.model.attribute.ComponentType;
import main.domain.model.attribute.MemoryGen;
import main.domain.model.attribute.Socket;
import main.domain.model.component.Cpu;
import main.domain.rule.specification.BuildSpecification;
import main.domain.rule.specification.PredicateSpecification;
import main.domain.rule.specification.Specs;
import main.pattern.specification.AndSpecification;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pattern Specification: operatori logici, implies (su cui si basano le regole con guardia) e dipendenze. */
class SpecificationTest {

    PcBuilder build = new PcBuilder("test");

    // specifiche banali (sempre vera / sempre falsa): si prova solo la logica, non le regole
    BuildSpecification alwaysTrue = new PredicateSpecification(b -> true, Set.of(ComponentType.CPU));
    BuildSpecification alwaysFalse = new PredicateSpecification(b -> false, Set.of(ComponentType.GPU));

    private static Cpu newCpu(int id) {
        return new Cpu(id, "AMD", "Ryzen " + id, 299.0, 105, Socket.AM5, 8, 16, 4.5, Set.of(MemoryGen.DDR5), true, false);
    }

    @Test
    void impliesIsFalseOnlyWhenTheGuardIsTrueAndTheCheckIsFalse() {
        assertTrue(alwaysTrue.implies(alwaysTrue).isSatisfiedBy(build));
        assertFalse(alwaysTrue.implies(alwaysFalse).isSatisfiedBy(build));
        assertTrue(alwaysFalse.implies(alwaysTrue).isSatisfiedBy(build));
        assertTrue(alwaysFalse.implies(alwaysFalse).isSatisfiedBy(build));   // guardia falsa: vera "a vuoto"
    }

    @Test
    void andOrAndNotFollowTheirTruthTables() {
        assertTrue(alwaysTrue.and(alwaysTrue).isSatisfiedBy(build));
        assertFalse(alwaysTrue.and(alwaysFalse).isSatisfiedBy(build));
        assertTrue(alwaysTrue.or(alwaysFalse).isSatisfiedBy(build));
        assertFalse(alwaysFalse.or(alwaysFalse).isSatisfiedBy(build));
        assertTrue(alwaysFalse.not().isSatisfiedBy(build));
        assertTrue(alwaysTrue.andNot(alwaysFalse).isSatisfiedBy(build));   // vero AND NOT falso
        assertFalse(alwaysFalse.orNot(alwaysTrue).isSatisfiedBy(build));   // falso OR NOT vero
    }

    @Test
    void aCombinedSpecificationDependsOnTheUnionOfItsParts() {
        assertEquals(Set.of(ComponentType.CPU, ComponentType.GPU), alwaysTrue.and(alwaysFalse).dependsOn());
        assertEquals(Set.of(ComponentType.CPU), alwaysTrue.not().dependsOn());
    }

    @Test
    void aSpecificationWithoutDependenciesCannotBeCombined() {
        var plain = new AndSpecification<PcBuilder>(alwaysTrue, alwaysTrue);   // non dichiara da cosa dipende

        assertThrows(IllegalArgumentException.class, () -> alwaysTrue.and(plain));
    }

    @Test
    void countSpecificationsCheckTheNumberOfComponents() {
        BuildSpecification exactlyOne = Specs.exactly(ComponentType.CPU, 1);
        BuildSpecification atMostOne = Specs.atMost(ComponentType.CPU, 1);
        BuildSpecification atLeastOne = Specs.atLeast(ComponentType.CPU, 1);

        assertFalse(exactlyOne.isSatisfiedBy(build));
        assertTrue(atMostOne.isSatisfiedBy(build));
        assertFalse(atLeastOne.isSatisfiedBy(build));

        build.addComponent(newCpu(1));
        assertTrue(exactlyOne.isSatisfiedBy(build));

        build.addComponent(newCpu(2));
        assertFalse(exactlyOne.isSatisfiedBy(build));
        assertFalse(atMostOne.isSatisfiedBy(build));
        assertTrue(atLeastOne.isSatisfiedBy(build));
    }
}
