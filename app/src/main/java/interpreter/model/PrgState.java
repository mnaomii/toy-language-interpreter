package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;

public class PrgState {
    private IDictionary<StringValue, BufferedReader> fileTable; // open files
    private IStack<IStmt> exeStack; // like a call stack
    private IDictionary<String, IValue> symTable; // symbols table
    private IList<IValue> out; // stdout -like
    private final IStmt originalProgram;
    private IHeap heap;
    private final int id;
    private static int nextId = 1;

    // synchronized: two threads may create program states at the same time
    private static synchronized int newId() { return nextId++; }

    // stores the five structures and the program, then pushes the program on the ExeStack
    public PrgState(IStack<IStmt> exeStack, IDictionary<String,IValue> symTable,
                    IList<IValue> out,
                    IDictionary<StringValue, BufferedReader> fileTable,
                    IStmt program, IHeap heap) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.originalProgram = program;
        this.heap = heap;
        this.id = newId();

        this.exeStack.push(program);
    }

    public static PrgState of(IStmt program){
        return new PrgState(new MyStack<>(), new MyDictionary<>(),
                            new MyList<>(),  new MyDictionary<>(),
                            program, new MyHeap());
    }

    public int getId() { return id; }

    public boolean isNotCompleted() { return !exeStack.isEmpty(); }

    // pops the top statement and executes it; the result is the new thread, if the statement creates one
    public Optional<PrgState> oneStep() throws MyException {
        if (exeStack.isEmpty())
            throw new StatementException("program state stack is empty");

        IStmt crtStmt = exeStack.pop();
        return crtStmt.execute(this);
    }

    public IStack<IStmt> getExeStack() {
        return exeStack;
    }

    public IHeap getHeap() { return heap; }

    public IDictionary<String, IValue> getSymTable() {
        return symTable;
    }

    public IList<IValue> getOut() {
        return out;
    }

    public IDictionary<StringValue, BufferedReader> getFileTable() {
        return fileTable;
    }

    public IStmt getOriginalProgram() {
        return originalProgram;
    }

    public void setExeStack(IStack<IStmt> exeStack) {
        this.exeStack = exeStack;
    }

    public void setHeap(IHeap heap){ this.heap = heap;}

    public void setSymTable(IDictionary<String, IValue> symTable) {
        this.symTable = symTable;
    }

    public void setOut(IList<IValue> out) {
        this.out = out;
    }

    public void setFileTable(IDictionary<StringValue, BufferedReader> fileTable) {
        this.fileTable = fileTable;
    }

    @Override
    public String toString() {
        return "Id: " + id + "\nExestack : " + exeStack.toString() + "\nOut: "
                + out.toString() + "\nSymTable: " + symTable.toString();


    }

    public String toLogString() {
        var sb = new StringBuilder();
        sb.append("Id: ").append(id).append('\n');
        sb.append("ExeStack:\n");
        exeStack.toList().forEach(s -> sb.append(s).append('\n'));
        sb.append("SymTable:\n");
        symTable.toMap().forEach((k, v) ->
                sb.append(k).append(" --> ").append(v).append('\n'));
        sb.append("Out:\n");
        out.toList().forEach(v -> sb.append(v).append('\n'));
        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(f -> sb.append(f.val()).append('\n'));
        sb.append("Heap:\n").append(this.heap.toString());
        return sb.toString();
    }
}
