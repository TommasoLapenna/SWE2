package main.application;

import main.domain.model.BuildView;
import main.domain.rule.Severity;
import main.domain.rule.Violation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Checkout works only on the read-only BuildView, never on PcBuilder: it cannot modify the build.
 * The view is live (it always shows the current build), so checkout() freezes it into an Order.
 */
public class Checkout {
    private final BuildView build;

    public Checkout(BuildView build) {
        this.build = Objects.requireNonNull(build, "build");
    }

    public BuildView getBuild() {
        return build;
    }

    /**
     * Freezes the current build into an Order.
     * Warnings do not block the checkout and are kept in the order, errors do.
     *
     * @param violations the active violations of the build (from CompatibilityChecker)
     * @throws IllegalStateException if at least one violation has severity ERROR
     */
    public Order checkout(List<Violation> violations) {
        Objects.requireNonNull(violations, "violations");
        List<Violation> errors = violations.stream().filter(v -> v.severity() == Severity.ERROR).toList();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Checkout refused, the build has " + errors.size()
                    + " error(s), first: " + errors.getFirst().getMessage());
        }
        List<Violation> warnings = violations.stream().filter(v -> v.severity() == Severity.WARNING).toList();
        return new Order(build.name(), build.components(), warnings, LocalDateTime.now());
    }
}
