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
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StmtTypeCheckTest {
    private static final ValueExp TRUE = new ValueExp(new BoolValue(true));
    private static final ValueExp FILE = new ValueExp(new StringValue("f.txt"));
    private static final ValueExp ONE = new ValueExp(new IntValue(1));
    private static final IStmt NOP = new NopStmt();
    private static final IStmt DECLARE_W = new VarDeclStmt("w", new IntType());
    private static final IStmt USE_W = new PrintStmt(new VarExp("w"));
    private static final IStmt BAD = new AssignStmt("u", ONE);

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

    @Test
    void ifWithWellTypedPartsIsAccepted() throws MyException {
        typeEnv.put("v", new IntType());
        var s = new IfStmt(TRUE, new AssignStmt("v", ONE), NOP);
        assertSame(typeEnv, s.typecheck(typeEnv));
    }

    @Test
    void variableDeclaredInsideIfIsNotInTheResultingEnvironment() throws MyException {
        assertFalse(new IfStmt(TRUE, DECLARE_W, NOP).typecheck(typeEnv).isDefined("w"));
    }

    @Test
    void usingAVariableDeclaredInsideIfAfterItThrows() {
        var s = new CompStmt(new IfStmt(TRUE, DECLARE_W, NOP), USE_W);
        assertThrows(TypeCheckException.class, () -> s.typecheck(typeEnv));
    }

    @Test
    void ifBranchesSeeVariablesDeclaredBefore() throws MyException {
        var s = new CompStmt(DECLARE_W, new IfStmt(TRUE, USE_W, USE_W));
        s.typecheck(typeEnv);
    }

    @Test
    void ifWithNonBooleanConditionThrows() {
        assertThrows(TypeCheckException.class, () -> new IfStmt(ONE, NOP, NOP).typecheck(typeEnv));
    }

    @Test
    void ifWithAnErrorOnlyInTheElseBranchThrows() {
        assertThrows(TypeCheckException.class, () -> new IfStmt(TRUE, NOP, BAD).typecheck(typeEnv));
    }

    @Test
    void ifWithAnErrorOnlyInTheThenBranchThrows() {
        assertThrows(TypeCheckException.class, () -> new IfStmt(TRUE, BAD, NOP).typecheck(typeEnv));
    }

    @Test
    void bothIfBranchesMayDeclareTheSameName() throws MyException {
        new IfStmt(TRUE, DECLARE_W, DECLARE_W).typecheck(typeEnv);
    }

    @Test
    void redeclaringAnOuterVariableInsideIfThrows() {
        typeEnv.put("w", new IntType());
        assertThrows(TypeCheckException.class, () -> new IfStmt(TRUE, DECLARE_W, NOP).typecheck(typeEnv));
    }

    @Test
    void whileWithWellTypedBodyIsAccepted() throws MyException {
        typeEnv.put("v", new IntType());
        var s = new WhileStmt(TRUE, new AssignStmt("v", ONE));
        assertSame(typeEnv, s.typecheck(typeEnv));
    }

    @Test
    void variableDeclaredInsideWhileIsNotInTheResultingEnvironment() throws MyException {
        assertFalse(new WhileStmt(TRUE, DECLARE_W).typecheck(typeEnv).isDefined("w"));
    }

    @Test
    void usingAVariableDeclaredInsideWhileAfterItThrows() {
        var s = new CompStmt(new WhileStmt(TRUE, DECLARE_W), USE_W);
        assertThrows(TypeCheckException.class, () -> s.typecheck(typeEnv));
    }

    @Test
    void whileBodySeesVariablesDeclaredBefore() throws MyException {
        new CompStmt(DECLARE_W, new WhileStmt(TRUE, USE_W)).typecheck(typeEnv);
    }

    @Test
    void whileWithNonBooleanConditionThrows() {
        assertThrows(TypeCheckException.class, () -> new WhileStmt(ONE, NOP).typecheck(typeEnv));
    }

    @Test
    void whileWithAnErrorInTheBodyThrows() {
        assertThrows(TypeCheckException.class, () -> new WhileStmt(TRUE, BAD).typecheck(typeEnv));
    }

    @Test
    void redeclaringAnOuterVariableInsideWhileThrows() {
        typeEnv.put("w", new IntType());
        assertThrows(TypeCheckException.class, () -> new WhileStmt(TRUE, DECLARE_W).typecheck(typeEnv));
    }

    @Test
    void forkWithWellTypedStatementIsAccepted() throws MyException {
        typeEnv.put("v", new IntType());
        var s = new ForkStmt(new AssignStmt("v", ONE));
        assertSame(typeEnv, s.typecheck(typeEnv));
    }

    @Test
    void variableDeclaredInsideForkIsNotInTheResultingEnvironment() throws MyException {
        assertFalse(new ForkStmt(DECLARE_W).typecheck(typeEnv).isDefined("w"));
    }

    @Test
    void usingAVariableDeclaredInsideForkAfterItThrows() {
        var s = new CompStmt(new ForkStmt(DECLARE_W), USE_W);
        assertThrows(TypeCheckException.class, () -> s.typecheck(typeEnv));
    }

    @Test
    void forkSeesVariablesDeclaredBefore() throws MyException {
        new CompStmt(DECLARE_W, new ForkStmt(USE_W)).typecheck(typeEnv);
    }

    @Test
    void forkWithAnErrorInTheStatementThrows() {
        assertThrows(TypeCheckException.class, () -> new ForkStmt(BAD).typecheck(typeEnv));
    }

    @Test
    void redeclaringAnOuterVariableInsideForkThrows() {
        typeEnv.put("w", new IntType());
        assertThrows(TypeCheckException.class, () -> new ForkStmt(DECLARE_W).typecheck(typeEnv));
    }

    @Test
    void newOfTheRightTypeIsAccepted() throws MyException {
        typeEnv.put("v", new RefType(new IntType()));
        assertSame(typeEnv, new NewStmt("v", ONE).typecheck(typeEnv));
    }

    @Test
    void newOfARefIntIntoARefRefIntVariableIsAccepted() throws MyException {
        typeEnv.put("v", new RefType(new RefType(new IntType())));
        var e = new ValueExp(new RefValue(1, new IntType()));
        assertSame(typeEnv, new NewStmt("v", e).typecheck(typeEnv));
    }

    @Test
    void newWithTheWrongExpressionTypeThrows() {
        typeEnv.put("v", new RefType(new IntType()));
        assertThrows(TypeCheckException.class, () -> new NewStmt("v", TRUE).typecheck(typeEnv));
    }

    @Test
    void newOnAVariableThatIsNotAReferenceThrows() {
        typeEnv.put("v", new IntType());
        assertThrows(TypeCheckException.class, () -> new NewStmt("v", ONE).typecheck(typeEnv));
    }

    @Test
    void newOnAnUndeclaredVariableThrows() {
        assertThrows(TypeCheckException.class, () -> new NewStmt("v", ONE).typecheck(typeEnv));
    }

    @Test
    void wHOfTheRightTypeIsAccepted() throws MyException {
        typeEnv.put("v", new RefType(new IntType()));
        assertSame(typeEnv, new WriteHeapStmt("v", ONE).typecheck(typeEnv));
    }

    @Test
    void wHOfARefIntIntoARefRefIntVariableIsAccepted() throws MyException {
        typeEnv.put("v", new RefType(new RefType(new IntType())));
        var e = new ValueExp(new RefValue(1, new IntType()));
        assertSame(typeEnv, new WriteHeapStmt("v", e).typecheck(typeEnv));
    }

    @Test
    void wHWithTheWrongExpressionTypeThrows() {
        typeEnv.put("v", new RefType(new IntType()));
        assertThrows(TypeCheckException.class, () -> new WriteHeapStmt("v", TRUE).typecheck(typeEnv));
    }

    @Test
    void wHOnAVariableThatIsNotAReferenceThrows() {
        typeEnv.put("v", new IntType());
        assertThrows(TypeCheckException.class, () -> new WriteHeapStmt("v", ONE).typecheck(typeEnv));
    }

    @Test
    void wHOnAnUndeclaredVariableThrows() {
        assertThrows(TypeCheckException.class, () -> new WriteHeapStmt("v", ONE).typecheck(typeEnv));
    }

    @Test
    void openRFileOfAStringIsAccepted() throws MyException {
        assertSame(typeEnv, new OpenRFileStmt(FILE).typecheck(typeEnv));
    }

    @Test
    void openRFileOfANonStringThrows() {
        assertThrows(TypeCheckException.class, () -> new OpenRFileStmt(ONE).typecheck(typeEnv));
    }

    @Test
    void closeRFileOfAStringIsAccepted() throws MyException {
        assertSame(typeEnv, new CloseRFileStmt(FILE).typecheck(typeEnv));
    }

    @Test
    void closeRFileOfANonStringThrows() {
        assertThrows(TypeCheckException.class, () -> new CloseRFileStmt(ONE).typecheck(typeEnv));
    }

    @Test
    void readFileIntoAnIntVariableIsAccepted() throws MyException {
        typeEnv.put("v", new IntType());
        assertSame(typeEnv, new ReadFileStmt(FILE, "v").typecheck(typeEnv));
    }

    @Test
    void readFileWithANonStringFileNameThrows() {
        typeEnv.put("v", new IntType());
        assertThrows(TypeCheckException.class, () -> new ReadFileStmt(ONE, "v").typecheck(typeEnv));
    }

    @Test
    void readFileIntoAnUndeclaredVariableThrows() {
        assertThrows(TypeCheckException.class, () -> new ReadFileStmt(FILE, "v").typecheck(typeEnv));
    }

    @Test
    void readFileIntoANonIntVariableThrows() {
        typeEnv.put("v", new BoolType());
        assertThrows(TypeCheckException.class, () -> new ReadFileStmt(FILE, "v").typecheck(typeEnv));
    }
}
