package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyStack;
import interpreter.model.type.IType;

import java.util.Optional;

public record ForkStmt(IStmt stmt) implements IStmt {
    // the child gets its own stack and a copy of the SymTable; Out, FileTable and Heap are shared
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        PrgState child = new PrgState(new MyStack<>(), state.getSymTable().copy(),
                state.getOut(), state.getFileTable(), stmt, state.getHeap());
        return Optional.of(child);
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        stmt.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override
    public String toString() {
        return "fork(" + stmt + ")";
    }
}
