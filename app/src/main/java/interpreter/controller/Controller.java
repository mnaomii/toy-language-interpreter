package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {

        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    // keeps only the threads that still have something to execute
    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    // executes one step of every thread in parallel and adds the new threads to the list;
    // every state is logged before and after the step, and displayed after it if displayFlag is on
    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList)
            repo.logPrgStateExec(prg);

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add);
            } catch (ExecutionException e) {   // a statement failed in a worker thread
                if (e.getCause() instanceof MyException me) throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);

        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
            if(displayFlag) display(prg);
        }
        repo.setPrgList(prgList);
    }

    // runs rounds until all the threads have completed: collect the garbage, then one step of every thread
    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            if(displayFlag) prgList.forEach(this::display);

            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();   // also after an error
        }
    }

    // the heap is shared, so a location is kept if the SymTable of any thread reaches it;
    // called between two rounds, when no worker thread is running
    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList());
        IHeap heap = prgList.getFirst().getHeap();
        heap.setContent(GarbageCollector.safeGarbageCollector(roots, heap.getContent()));
    }

    private void display(PrgState state) {
        System.out.print(state.toString() + "\n\n");
    }
}
