package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StmtTypeCheckTest {
    private IDictionary<String, IType> typeEnv;

    @BeforeEach
    void setUp() {
        typeEnv = new MyDictionary<>();
    }

    @Test
    void declarationAddsTheVariableWithItsType() throws MyException {
        var result = new VarDeclStmt("v", new IntType()).typecheck(typeEnv);
        assertEquals(new IntType(), result.lookup("v"));
    }

    @Test
    void declaringTheSameNameTwiceThrows() {
        typeEnv.put("v", new IntType());
        assertThrows(TypeCheckException.class, () -> new VarDeclStmt("v", new BoolType()).typecheck(typeEnv));
    }

    @Test
    void assignmentOfTheRightTypeLeavesTheEnvironmentUnchanged() throws MyException {
        typeEnv.put("v", new IntType());
        var before = typeEnv.toMap();
        var result = new AssignStmt("v", new ValueExp(new IntValue(2))).typecheck(typeEnv);
        assertEquals(before, result.toMap());
    }

    @Test
    void assignmentOfTheWrongTypeThrowsAndNamesBothTypes() {
        typeEnv.put("v", new IntType());
        var e = assertThrows(TypeCheckException.class,
                () -> new AssignStmt("v", new ValueExp(new BoolValue(true))).typecheck(typeEnv));
        assertTrue(e.getMessage().contains("int"));
        assertTrue(e.getMessage().contains("bool"));
    }

    @Test
    void assignmentToAnUndeclaredVariableThrows() {
        assertThrows(TypeCheckException.class,
                () -> new AssignStmt("v", new ValueExp(new IntValue(2))).typecheck(typeEnv));
    }

    @Test
    void assigningRefIntToRefRefIntThrows() {
        typeEnv.put("v", new RefType(new RefType(new IntType())));
        var e = new ValueExp(new RefValue(1, new IntType()));
        assertThrows(TypeCheckException.class, () -> new AssignStmt("v", e).typecheck(typeEnv));
    }

    @Test
    void printOfAWellTypedExpressionIsAccepted() throws MyException {
        typeEnv.put("v", new IntType());
        var e = new ArithExp(ArithOp.ADD, new VarExp("v"), new ValueExp(new IntValue(1)));
        assertSame(typeEnv, new PrintStmt(e).typecheck(typeEnv));
    }

    @Test
    void printOfAnIllTypedExpressionThrows() {
        var e = new ArithExp(ArithOp.ADD, new ValueExp(new BoolValue(true)), new ValueExp(new IntValue(1)));
        assertThrows(TypeCheckException.class, () -> new PrintStmt(e).typecheck(typeEnv));
    }

    @Test
    void compoundPassesTheFirstEnvironmentToTheSecond() throws MyException {
        var s = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new IntValue(2))));
        assertEquals(new IntType(), s.typecheck(typeEnv).lookup("v"));
    }

    @Test
    void compoundWithAnErrorInTheFirstPartThrows() {
        var s = new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(2))),
                new VarDeclStmt("v", new IntType()));
        assertThrows(TypeCheckException.class, () -> s.typecheck(typeEnv));
    }

    @Test
    void compoundWithAnErrorInTheSecondPartThrows() {
        var s = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true))));
        assertThrows(TypeCheckException.class, () -> s.typecheck(typeEnv));
    }

    @Test
    void nopLeavesTheEnvironmentUnchanged() throws MyException {
        typeEnv.put("v", new IntType());
        var before = typeEnv.toMap();
        assertEquals(before, new NopStmt().typecheck(typeEnv).toMap());
    }
}
