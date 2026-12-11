package interpreter.view;

import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.CloseRFileStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.IfStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.OpenRFileStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.ReadFileStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.stmt.WhileStmt;
import interpreter.model.stmt.WriteHeapStmt;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

// the example programs, built as object trees
public class Examples {
    // int v; v = 2; print(v)
    public static final IStmt EX1 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(2))),
                    new PrintStmt(new VarExp("v"))));

    // int a; int b; a = 2 + 3 * 5; b = a + 1; print(b)
    public static final IStmt EX2 = new CompStmt(new VarDeclStmt("a", new IntType()),
            new CompStmt(new VarDeclStmt("b", new IntType()),
                    new CompStmt(new AssignStmt("a",
                            new ArithExp(ArithOp.ADD, new ValueExp(new IntValue(2)),
                                    new ArithExp(ArithOp.MUL, new ValueExp(new IntValue(3)), new ValueExp(new IntValue(5))))),
                            new CompStmt(new AssignStmt("b",
                                    new ArithExp(ArithOp.ADD, new VarExp("a"), new ValueExp(new IntValue(1)))),
                                    new PrintStmt(new VarExp("b"))))));

    // bool a; int v; a = true; (if a then v = 2 else v = 3); print(v)
    public static final IStmt EX3 = new CompStmt(new VarDeclStmt("a", new BoolType()),
            new CompStmt(new VarDeclStmt("v", new IntType()),
                    new CompStmt(new AssignStmt("a", new ValueExp(new BoolValue(true))),
                            new CompStmt(new IfStmt(new VarExp("a"),
                                    new AssignStmt("v", new ValueExp(new IntValue(2))),
                                    new AssignStmt("v", new ValueExp(new IntValue(3)))),
                                    new PrintStmt(new VarExp("v"))))));

    // string varf; varf = fileName; openRFile(varf); int varc;
    // readFile(varf, varc); print(varc); readFile(varf, varc); print(varc); closeRFile(varf)
    // the file name is a parameter, so the tests can run it on temporary files
    public static IStmt fileExample(String fileName) {
        return new CompStmt(new VarDeclStmt("varf", new StringType()),
                new CompStmt(new AssignStmt("varf", new ValueExp(new StringValue(fileName))),
                new CompStmt(new OpenRFileStmt(new VarExp("varf")),
                new CompStmt(new VarDeclStmt("varc", new IntType()),
                new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                new CompStmt(new PrintStmt(new VarExp("varc")),
                new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                new CompStmt(new PrintStmt(new VarExp("varc")),
                        new CloseRFileStmt(new VarExp("varf"))))))))));
    }

    // the file example on test.in from the project root
    public static final IStmt EX4 = fileExample("test.in");

    // int a; int b; a = 5; b = 7; (if a < b then print(a) else print(b))
    public static final IStmt EX5 = new CompStmt(new VarDeclStmt("a", new IntType()),
            new CompStmt(new VarDeclStmt("b", new IntType()),
                    new CompStmt(new AssignStmt("a", new ValueExp(new IntValue(5))),
                            new CompStmt(new AssignStmt("b", new ValueExp(new IntValue(7))),
                                    new IfStmt(new RelationalExp(RelOp.LT, new VarExp("a"), new VarExp("b")),
                                            new PrintStmt(new VarExp("a")),
                                            new PrintStmt(new VarExp("b")))))));

    public static final IStmt EX6 = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
            new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
            new CompStmt(new NewStmt("a", new VarExp("v")),
            new CompStmt(new PrintStmt(new VarExp("v")),
                    new PrintStmt(new VarExp("a")))))));

    public static final IStmt EX7 = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
            new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
            new CompStmt(new NewStmt("a", new VarExp("v")),
            new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                    new PrintStmt(new ArithExp(ArithOp.ADD,
                            new ReadHeapExp(new ReadHeapExp(new VarExp("a"))),
                            new ValueExp(new IntValue(5)))))))));

    public static final IStmt EX8 = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
            new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
            new CompStmt(new WriteHeapStmt("v", new ValueExp(new IntValue(30))),
                    new PrintStmt(new ArithExp(ArithOp.ADD,
                            new ReadHeapExp(new VarExp("v")), new ValueExp(new IntValue(5))))))));

    public static final IStmt EX9 = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
            new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
            new CompStmt(new NewStmt("a", new VarExp("v")),
            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))),
                    new PrintStmt(new ReadHeapExp(new ReadHeapExp(new VarExp("a")))))))));

    public static final IStmt EX10 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(4))),
            new CompStmt(new WhileStmt(
                    new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                    new CompStmt(new PrintStmt(new VarExp("v")),
                            new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                    new VarExp("v"), new ValueExp(new IntValue(1)))))),
                    new PrintStmt(new VarExp("v")))));

    // int v; Ref int a; v = 10; new(a, 22);
    // fork(wH(a, 30); v = 32; print(v); print(rH(a))); print(v); print(rH(a))
    public static final IStmt EX11 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
            new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(10))),
            new CompStmt(new NewStmt("a", new ValueExp(new IntValue(22))),
            new CompStmt(new ForkStmt(
                    new CompStmt(new WriteHeapStmt("a", new ValueExp(new IntValue(30))),
                    new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(32))),
                    new CompStmt(new PrintStmt(new VarExp("v")),
                            new PrintStmt(new ReadHeapExp(new VarExp("a"))))))),
            new CompStmt(new PrintStmt(new VarExp("v")),
                    new PrintStmt(new ReadHeapExp(new VarExp("a")))))))));

    public static final IStmt EX12 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new AssignStmt("v", new ValueExp(new BoolValue(true))));

    public static final IStmt EX13 = new CompStmt(new VarDeclStmt("v", new IntType()),
            new IfStmt(new RelationalExp(RelOp.LT, new VarExp("v"), new ValueExp(new IntValue(1))),
                    new PrintStmt(new VarExp("v")),
                    new PrintStmt(new ArithExp(ArithOp.ADD,
                            new ValueExp(new BoolValue(true)), new ValueExp(new IntValue(1))))));
}
