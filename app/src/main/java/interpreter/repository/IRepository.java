package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.List;

public interface IRepository {
    List<PrgState> getPrgList();   // one program state per thread

    void setPrgList(List<PrgState> prgList);

    void logPrgStateExec(PrgState state) throws MyException;   // appends the given state to the log file
}
