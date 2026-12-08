package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    @Test
    void idsAreDistinct() {
        assertNotEquals(PrgState.of(new NopStmt()).getId(), PrgState.of(new NopStmt()).getId());
    }

    // states created at the same time by several Java threads never get the same id
    @Test
    void idsCreatedConcurrentlyAreDistinct() {
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> ids.add(PrgState.of(new NopStmt()).getId())));
        }   // waits for all the tasks
        assertEquals(10_000, ids.size());
    }

    // a state is completed once its stack is empty
    @Test
    void isNotCompletedUntilTheStackIsEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());
        state.oneStep();
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepExecutesTheTopStatement() throws MyException {
        PrgState state = PrgState.of(new PrintStmt(new ValueExp(new IntValue(7))));
        state.oneStep();
        assertEquals(new IntValue(7), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();
        assertThrows(StatementException.class, state::oneStep);
    }

    // the id comes first on the screen and in the log
    @Test
    void printsTheIdFirst() {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.toString().startsWith("Id: " + state.getId() + "\n"));
        assertTrue(state.toLogString().startsWith("Id: " + state.getId() + "\n"));
    }
}
