package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

// a statement changes the program state it receives and returns the new thread, if it creates one
public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;
}
