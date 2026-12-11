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
}
