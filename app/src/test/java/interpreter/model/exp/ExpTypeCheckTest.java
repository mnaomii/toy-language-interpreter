package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpTypeCheckTest {
    private IDictionary<String, IType> typeEnv;

    @BeforeEach
    void setUp() {
        typeEnv = new MyDictionary<>();
    }

    @Test
    void intValueHasIntType() throws MyException {
        assertEquals(new IntType(), new ValueExp(new IntValue(2)).typecheck(typeEnv));
    }

    @Test
    void boolValueHasBoolType() throws MyException {
        assertEquals(new BoolType(), new ValueExp(new BoolValue(true)).typecheck(typeEnv));
    }

    @Test
    void stringValueHasStringType() throws MyException {
        assertEquals(new StringType(), new ValueExp(new StringValue("a")).typecheck(typeEnv));
    }

    @Test
    void refValueHasRefTypeOfItsInnerType() throws MyException {
        var e = new ValueExp(new RefValue(1, new IntType()));
        assertEquals(new RefType(new IntType()), e.typecheck(typeEnv));
    }

    @Test
    void declaredVariableHasItsType() throws MyException {
        typeEnv.put("a", new BoolType());
        assertEquals(new BoolType(), new VarExp("a").typecheck(typeEnv));
    }

    @Test
    void undeclaredVariableThrows() {
        assertThrows(TypeCheckException.class, () -> new VarExp("a").typecheck(typeEnv));
    }

    @Test
    void everyArithOpGivesInt() throws MyException {
        for (var op : ArithOp.values()) {
            var e = new ArithExp(op, new ValueExp(new IntValue(1)), new ValueExp(new IntValue(2)));
            assertEquals(new IntType(), e.typecheck(typeEnv));
        }
    }

    @Test
    void everyRelOpGivesBool() throws MyException {
        for (var op : RelOp.values()) {
            var e = new RelationalExp(op, new ValueExp(new IntValue(1)), new ValueExp(new IntValue(2)));
            assertEquals(new BoolType(), e.typecheck(typeEnv));
        }
    }

    @Test
    void everyLogicOpGivesBool() throws MyException {
        for (var op : LogicOp.values()) {
            var e = new LogicExp(op, new ValueExp(new BoolValue(true)), new ValueExp(new BoolValue(false)));
            assertEquals(new BoolType(), e.typecheck(typeEnv));
        }
    }

    @Test
    void arithWithWrongOperandThrows() {
        var i = new ValueExp(new IntValue(1));
        var b = new ValueExp(new BoolValue(true));
        for (var op : ArithOp.values()) {
            assertThrows(TypeCheckException.class, () -> new ArithExp(op, b, i).typecheck(typeEnv));
            assertThrows(TypeCheckException.class, () -> new ArithExp(op, i, b).typecheck(typeEnv));
        }
    }

    @Test
    void relationalWithWrongOperandThrows() {
        var i = new ValueExp(new IntValue(1));
        var b = new ValueExp(new BoolValue(true));
        for (var op : RelOp.values()) {
            assertThrows(TypeCheckException.class, () -> new RelationalExp(op, b, i).typecheck(typeEnv));
            assertThrows(TypeCheckException.class, () -> new RelationalExp(op, i, b).typecheck(typeEnv));
        }
    }

    @Test
    void logicWithWrongOperandThrows() {
        var i = new ValueExp(new IntValue(1));
        var b = new ValueExp(new BoolValue(true));
        for (var op : LogicOp.values()) {
            assertThrows(TypeCheckException.class, () -> new LogicExp(op, i, b).typecheck(typeEnv));
            assertThrows(TypeCheckException.class, () -> new LogicExp(op, b, i).typecheck(typeEnv));
        }
    }

    @Test
    void readHeapOfRefIntGivesInt() throws MyException {
        typeEnv.put("v", new RefType(new IntType()));
        assertEquals(new IntType(), new ReadHeapExp(new VarExp("v")).typecheck(typeEnv));
    }

    @Test
    void readHeapOfRefRefIntGivesRefInt() throws MyException {
        typeEnv.put("v", new RefType(new RefType(new IntType())));
        assertEquals(new RefType(new IntType()), new ReadHeapExp(new VarExp("v")).typecheck(typeEnv));
    }

    @Test
    void readHeapOfNonReferenceThrows() {
        var e = new ReadHeapExp(new ValueExp(new IntValue(1)));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }

    @Test
    void undeclaredVariableInsideOperatorThrows() {
        var e = new ArithExp(ArithOp.ADD, new ValueExp(new IntValue(1)), new VarExp("a"));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }
}
