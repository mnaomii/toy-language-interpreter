package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    private final IStmt body = new AssignStmt("v", new ValueExp(new IntValue(32)));
    private PrgState parent;

    @BeforeEach
    void setUp() throws MyException {
        parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
    }

    @Test
    void childHasANewId() throws MyException {
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        assertNotEquals(parent.getId(), child.getId());
    }

    // the child runs only the forked statement, the parent keeps its own stack
    @Test
    void childStackHasOnlyTheForkedStatement() throws MyException {
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        assertEquals(List.of(body), child.getExeStack().toList());
        assertEquals(List.of(new NopStmt()), parent.getExeStack().toList());
    }

    @Test
    void heapFileTableAndOutAreShared() throws MyException {
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());
    }

    @Test
    void symTableIsACopy() throws MyException {
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(parent.getSymTable().toMap(), child.getSymTable().toMap());
    }

    // v = 32 in the child, the parent still has v = 0
    @Test
    void changeInTheChildIsNotSeenByTheParent() throws MyException {
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        child.oneStep();
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    // wH(a, 30) in the child changes the location the parent refers to
    @Test
    void heapWriteInTheChildIsSeenByTheParent() throws MyException {
        new VarDeclStmt("a", new RefType(new IntType())).execute(parent);
        new NewStmt("a", new ValueExp(new IntValue(22))).execute(parent);
        PrgState child = new ForkStmt(new WriteHeapStmt("a", new ValueExp(new IntValue(30))))
                .execute(parent).orElseThrow();
        child.oneStep();
        assertEquals(new IntValue(30), parent.getHeap().get(1));
    }

    // fork(fork(v = 32)): the child creates a thread of its own
    @Test
    void forkInsideAForkCreatesAnotherThread() throws MyException {
        PrgState child = new ForkStmt(new ForkStmt(body)).execute(parent).orElseThrow();
        PrgState grandchild = child.oneStep().orElseThrow();
        assertFalse(child.isNotCompleted());
        assertEquals(List.of(body), grandchild.getExeStack().toList());
    }

    @Test
    void printsTheForkedStatement() {
        assertEquals("fork(v = 32)", new ForkStmt(body).toString());
    }
}
