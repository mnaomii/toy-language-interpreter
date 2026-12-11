package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

// a statement changes the program state it receives and returns the new thread, if it creates one
public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;

    default IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        throw new TypeCheckException("typecheck is not implemented for " + this);
    }
}
