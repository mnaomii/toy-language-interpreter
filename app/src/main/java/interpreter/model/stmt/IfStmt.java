package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt {
    // S5: c = eval(cond); push thenS if c is true, otherwise push elseS
    // errors: c is not a bool -> StatementException
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue result;

        result = cond.eval(state.getSymTable(), state.getHeap());


        if( ! (result instanceof BoolValue(boolean c))) throw new StatementException("condition is not a boolean.");
        if(c)
            state.getExeStack().push(thenS);
        else
            state.getExeStack().push(elseS);

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(if (" + cond + ") then (" + thenS + ") else (" + elseS + "))";
    }
}
