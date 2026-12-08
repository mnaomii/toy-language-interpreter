package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {

        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    // takes the main program from the repository and runs oneStep until the ExeStack is empty;
    // the state at the start and after every step is always logged, and displayed if displayFlag is on
    public void allStep() throws MyException {

        PrgState program = repo.getPrgList().getFirst();
        repo.logPrgStateExec(program);
        if(displayFlag) display(program);

        while (program.isNotCompleted()) {
            program.oneStep();
            repo.logPrgStateExec(program);
            program.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(program.getSymTable().toMap().values()),
                    program.getHeap().getContent()));
            repo.logPrgStateExec(program);
            if(displayFlag) display(program);

        }

    }

    // prints the state, but only if displayFlag is on
    private void display(PrgState state) {
        System.out.print(state.toString() + "\n\n");
    }
}
