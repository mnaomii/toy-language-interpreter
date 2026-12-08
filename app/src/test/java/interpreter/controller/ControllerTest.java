package interpreter.controller;

import interpreter.exceptions.ExpressionException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;   // a new empty folder for every test, deleted afterwards

    // runs a whole program (display off, log in the temp folder) and returns the final state
    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        Controller controller = new Controller(new Repository(state, dir.resolve("log.txt").toString()), false);
        controller.allStep();
        return state;
    }

    // Ex1 runs to the end and prints 2
    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    // Ex2 runs to the end and prints 18
    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    // Ex3 runs to the end and prints 2
    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    // Ex4 on a file with 15 and 50 prints both numbers and closes the file at the end
    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState state = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    // Ex4 on an empty file prints 0 twice, because both reads hit the end of the file
    @Test
    void fileExampleOnEmptyFilePrintsZeroTwice() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState state = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), state.getOut().get(0));
        assertEquals(new IntValue(0), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    // Ex5: 5 < 7, so only the then branch runs and prints 5
    @Test
    void example5PrintsFive() throws Exception {
        PrgState state = run(Examples.EX5);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(5), state.getOut().get(0));
    }

    // Ex6 prints the two references; both locations stay in the heap
    @Test
    void example6PrintsTheReferences() throws Exception {
        PrgState state = run(Examples.EX6);
        var v = new RefValue(1, new IntType());
        var a = new RefValue(2, new RefType(new IntType()));
        assertEquals(List.of(v, a), state.getOut().toList());
        assertEquals(Map.of("v", v, "a", a), state.getSymTable().toMap());
        assertEquals(Map.of(1, new IntValue(20), 2, v), state.getHeap().getContent());
    }

    // Ex7 reads through one and two references: prints 20 and 25
    @Test
    void example7PrintsTwentyAndTwentyFive() throws Exception {
        PrgState state = run(Examples.EX7);
        assertEquals(List.of(new IntValue(20), new IntValue(25)), state.getOut().toList());
        assertEquals(Map.of(1, new IntValue(20), 2, new RefValue(1, new IntType())),
                state.getHeap().getContent());
    }

    // Ex8 overwrites location 1 with 30: prints 20 and 35
    @Test
    void example8PrintsTwentyAndThirtyFive() throws Exception {
        PrgState state = run(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), state.getOut().toList());
        assertEquals(Map.of("v", new RefValue(1, new IntType())), state.getSymTable().toMap());
        assertEquals(Map.of(1, new IntValue(30)), state.getHeap().getContent());
    }

    // Ex9 prints 20, because the safe collector keeps location 1 (reachable through a)
    @Test
    void example9PrintsTwenty() throws Exception {
        PrgState state = run(Examples.EX9);
        assertEquals(List.of(new IntValue(20)), state.getOut().toList());
    }

    // Ex10 counts down from 4, then prints the final 0
    @Test
    void example10CountsDownToZero() throws Exception {
        PrgState state = run(Examples.EX10);
        assertEquals(List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                state.getOut().toList());
    }

    // Ex11: the threads share the heap and Out, but each one has its own v;
    // the two threads never print in the same round, so the order of Out is always the same
    @Test
    void example11RunsTheForkedThread() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        Repository repo = new Repository(main, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        PrgState child = repo.getPrgList().getFirst();   // the last one to finish

        var a = new RefValue(1, new IntType());
        assertNotEquals(main.getId(), child.getId());
        assertEquals(Map.of("v", new IntValue(10), "a", a), main.getSymTable().toMap());
        assertEquals(Map.of("v", new IntValue(32), "a", a), child.getSymTable().toMap());
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());
        assertEquals(List.of(new IntValue(10), new IntValue(30), new IntValue(32), new IntValue(30)),
                main.getOut().toList());
    }

    // Ref int v; new(v, 20); new(v, 30); nop: location 1 is garbage, removed before the round of nop
    @Test
    void garbageCollectorRunsBeforeEveryRound() throws Exception {
        PrgState state = run(new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))), new NopStmt()))));
        assertEquals(Map.of(2, new IntValue(30)), state.getHeap().getContent());
    }

    // Ref int a; new(a, 22); fork(nop; nop; print(rH(a))); new(a, 30); print(rH(a))
    // the main thread moves a to location 2, so only the child still refers to location 1;
    // when the main thread has ended, location 2 is the garbage
    @Test
    void garbageCollectorKeepsWhatOnlyAChildReaches() throws Exception {
        IStmt printA = new PrintStmt(new ReadHeapExp(new VarExp("a")));
        PrgState state = run(new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(22))),
                new CompStmt(new ForkStmt(new CompStmt(new NopStmt(), new CompStmt(new NopStmt(), printA))),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(30))), printA)))));
        assertEquals(List.of(new IntValue(30), new IntValue(22)), state.getOut().toList());
        assertEquals(Map.of(1, new IntValue(22)), state.getHeap().getContent());
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();
        Controller controller = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(completed, running)));
    }

    // fork(print(x)) with x not declared: the error of the child reaches the caller unchanged
    @Test
    void errorInAChildThreadIsReported() {
        assertThrows(ExpressionException.class, () -> run(new ForkStmt(new PrintStmt(new VarExp("x")))));
    }

    // after allStep the log has the id and the five sections in this order, even with display off
    @Test
    void logFileContainsTheIdAndTheFiveSectionsInOrder() throws Exception {
        PrgState state = run(Examples.EX1);

        String log = Files.readString(dir.resolve("log.txt"));
        assertTrue(log.startsWith("Id: " + state.getId()));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
            c = log.indexOf("Out:"), d = log.indexOf("FileTable:"), e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }
}
