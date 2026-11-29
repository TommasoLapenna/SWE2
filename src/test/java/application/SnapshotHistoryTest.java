package application;

import main.application.SnapshotHistory;
import main.pattern.memento.Memento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Caretaker del Memento: due pile (undo e redo). Al posto di PcBuilder c'e' un "originator" finto,
 * un intero che rappresenta lo stato corrente, cosi' si prova solo il comportamento delle pile.
 */
class SnapshotHistoryTest {

    /** Snapshot finto: ricorda solo il valore dello stato. */
    record State(int value) implements Memento {}

    int current;
    SnapshotHistory history;

    @BeforeEach
    void setUp() {
        current = 0;
        history = new SnapshotHistory(() -> new State(current));
    }

    /** Come fa la sessione: salva lo stato prima di ogni modifica. */
    private void change(int newValue) {
        history.save();
        current = newValue;
    }

    /** Come fa PcBuilder.restoreMemento: lo stato diventa quello dello snapshot. */
    private void restore(Memento m) {
        current = ((State) m).value();
    }

    @Test
    void atTheStartThereIsNothingToUndoOrRedo() {
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    void undoGoesBackAndRedoGoesForward() {
        change(1);

        restore(history.undo());
        assertEquals(0, current);
        assertTrue(history.canRedo());

        restore(history.redo());
        assertEquals(1, current);
    }

    @Test
    void severalUndosGoBackInReverseOrder() {
        change(1);
        change(2);
        change(3);

        restore(history.undo());
        assertEquals(2, current);
        restore(history.undo());
        assertEquals(1, current);
        restore(history.undo());
        assertEquals(0, current);
        assertFalse(history.canUndo());
    }

    @Test
    void aNewChangeAfterAnUndoDeletesTheRedoHistory() {
        change(1);
        restore(history.undo());

        change(5);

        assertFalse(history.canRedo());
    }

    @Test
    void undoWithAnEmptyHistoryThrows() {
        // la Facade controlla canUndo() prima di chiamarlo, la classe da sola invece lancia l'eccezione
        assertThrows(NoSuchElementException.class, () -> history.undo());
    }
}
