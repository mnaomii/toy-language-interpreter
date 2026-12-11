package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.IfStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.stmt.WhileStmt;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    private static void assertRejected(IStmt program, String... messageParts) {
        var e = assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
        for (var part : messageParts)
            assertTrue(e.getMessage().contains(part), e.getMessage());
    }

    @Test
    void examples1To11AreAccepted() throws MyException {
        var programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4, Examples.EX5,
                Examples.EX6, Examples.EX7, Examples.EX8, Examples.EX9, Examples.EX10, Examples.EX11);
        for (var program : programs)
            program.typecheck(emptyEnv());
    }

    @Test
    void example12IsRejected() {
        assertRejected(Examples.EX12, "int", "bool");
    }

    @Test
    void example13IsRejected() {
        assertRejected(Examples.EX13, "first operand");
    }

    // Ref int a; new(a, true)
    @Test
    void newWithTheWrongTypeIsRejected() {
        var program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new NewStmt("a", new ValueExp(new BoolValue(true))));
        assertRejected(program, "Ref(int)", "bool");
    }

    // int v; while (v) print(v)
    @Test
    void whileWithAnIntConditionIsRejected() {
        var program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new WhileStmt(new VarExp("v"), new PrintStmt(new VarExp("v"))));
        assertRejected(program, "not a boolean");
    }

    // int v; print(rH(v))
    @Test
    void readHeapOfAnIntIsRejected() {
        var program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new PrintStmt(new ReadHeapExp(new VarExp("v"))));
        assertRejected(program, "not a reference");
    }

    // bool c; c = true; (if c then int x else int x); print(x)
    @Test
    void variableDeclaredInBothBranchesIsNotVisibleAfterTheIf() {
        var program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new AssignStmt("c", new ValueExp(new BoolValue(true))),
                new CompStmt(new IfStmt(new VarExp("c"),
                        new VarDeclStmt("x", new IntType()),
                        new VarDeclStmt("x", new IntType())),
                        new PrintStmt(new VarExp("x")))));
        assertRejected(program, "variable x is not declared");
    }

    // int v; fork(int w); print(w)
    @Test
    void variableDeclaredInForkIsNotVisibleAfterIt() {
        var program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new ForkStmt(new VarDeclStmt("w", new IntType())),
                        new PrintStmt(new VarExp("w"))));
        assertRejected(program, "variable w is not declared");
    }

    // bool c; while (c) int x; print(x)
    @Test
    void variableDeclaredInWhileIsNotVisibleAfterIt() {
        var program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new WhileStmt(new VarExp("c"), new VarDeclStmt("x", new IntType())),
                        new PrintStmt(new VarExp("x"))));
        assertRejected(program, "variable x is not declared");
    }
}
