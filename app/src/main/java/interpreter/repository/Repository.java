package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> states = new ArrayList<>();
    private final String logFilePath;

    // stores the main program in the list and remembers where to write the log
    public Repository(PrgState initial, String logFilePath) {
        states.add(initial);
        this.logFilePath = logFilePath;
    }

    // both work with copies, so the controller and the repository never change the same list object
    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(states);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        states = new ArrayList<>(prgList);
    }

    // opens the log file in append mode, writes the given state and closes the file again,
    // so everything logged so far is kept even if the program stops with an error
    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        try (var logFile = new PrintWriter(
                new BufferedWriter(new FileWriter(logFilePath, true)))) {   // true = append
            logFile.println(state.toLogString());
        } catch (IOException e) {
            throw new RepositoryException("cannot write the log file " + logFilePath
                    + ": " + e.getMessage());
        }
    }
}
