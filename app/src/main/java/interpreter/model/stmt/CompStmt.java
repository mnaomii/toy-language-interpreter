package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record CompStmt(IStmt first, IStmt second) implements IStmt {
    // S1: push second, then first (so first runs next)
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        state.getExeStack().push(second);
        state.getExeStack().push(first);

        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        return second.typecheck(first.typecheck(typeEnv));
    }

    @Override
    public String toString() {
        return "(" + first + "; " + second + ")";
    }
}
