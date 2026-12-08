package interpreter.repository;

import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {
    @TempDir
    Path dir;

    private PrgState main;
    private PrgState other;
    private IRepository repo;

    @BeforeEach
    void setUp() {
        main = PrgState.of(new NopStmt());
        other = PrgState.of(new NopStmt());
        repo = new Repository(main, dir.resolve("log.txt").toString());
    }

    // only the main program is there at the start
    @Test
    void startsWithTheMainProgram() {
        assertEquals(List.of(main), repo.getPrgList());
    }

    @Test
    void setPrgListReplacesTheStates() {
        repo.setPrgList(List.of(main, other));
        assertEquals(List.of(main, other), repo.getPrgList());
    }

    // changing the list we got does not change the repository
    @Test
    void getPrgListReturnsACopy() {
        repo.getPrgList().add(other);
        assertEquals(List.of(main), repo.getPrgList());
    }

    // changing the list we gave does not change the repository
    @Test
    void setPrgListStoresACopy() {
        List<PrgState> states = new ArrayList<>(List.of(main));
        repo.setPrgList(states);
        states.add(other);
        assertEquals(List.of(main), repo.getPrgList());
    }

    // the log gets the states it is given, one after the other
    @Test
    void logAppendsTheGivenState() throws Exception {
        repo.logPrgStateExec(other);
        repo.logPrgStateExec(main);
        String log = Files.readString(dir.resolve("log.txt"));
        assertTrue(log.startsWith("Id: " + other.getId() + "\n"));
        assertTrue(log.contains("Id: " + main.getId() + "\n"));
    }

    // a folder cannot be opened as a log file
    @Test
    void logToAnInvalidPathThrows() {
        IRepository broken = new Repository(main, dir.toString());
        assertThrows(RepositoryException.class, () -> broken.logPrgStateExec(main));
    }
}
