package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class StmtResultTest {
    @TempDir
    Path dir;

    private static void assertNoNewThread(List<IStmt> statements) throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        for (IStmt stmt : statements)
            assertEquals(Optional.empty(), stmt.execute(state), stmt.toString());
    }

    // the basic statements only change the state they receive
    @Test
    void basicStatementsCreateNoThread() throws MyException {
        var one = new ValueExp(new IntValue(1));
        var yes = new ValueExp(new BoolValue(true));
        var nop = new NopStmt();
        assertNoNewThread(List.of(nop, new VarDeclStmt("v", new IntType()), new AssignStmt("v", one),
                new PrintStmt(one), new CompStmt(nop, nop), new IfStmt(yes, nop, nop), new WhileStmt(yes, nop)));
    }

    @Test
    void heapStatementsCreateNoThread() throws MyException {
        var one = new ValueExp(new IntValue(1));
        assertNoNewThread(List.of(new VarDeclStmt("a", new RefType(new IntType())),
                new NewStmt("a", one), new WriteHeapStmt("a", one)));
    }

    @Test
    void fileStatementsCreateNoThread() throws Exception {
        Path in = dir.resolve("numbers.in");
        Files.writeString(in, "15\n");
        var file = new ValueExp(new StringValue(in.toString()));
        assertNoNewThread(List.of(new VarDeclStmt("x", new IntType()),
                new OpenRFileStmt(file), new ReadFileStmt(file, "x"), new CloseRFileStmt(file)));
    }
}
