package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

import java.util.Optional;

public record AssignStmt(String id, IExp exp) implements IStmt {
    // S2: v = eval(exp), then update id -> v in the SymTable
    // errors: id not declared, type of v differs from the type of id -> StatementException
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        IValue v;
        try {
            v = state.getSymTable().lookup(id);
        } catch (MyException e) { throw new StatementException(e.getMessage()); }

        if( v == null) throw new StatementException("Variable not declared.");

        IValue result = exp.eval(state.getSymTable(), state.getHeap());
        if( !( result.getType().equals(v.getType()) ) ) throw new StatementException("Assignment to wrong type.");

        state.getSymTable().update(id, result);
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(id))
            throw new TypeCheckException("variable " + id + " is not declared");

        var typeVar = typeEnv.lookup(id);
        var typeExp = exp.typecheck(typeEnv);
        if (!typeVar.equals(typeExp))
            throw new TypeCheckException("assignment " + this + ": the variable has type " + typeVar
                    + ", the expression has type " + typeExp);

        return typeEnv;
    }

    @Override
    public String toString() {
        return id + " = " + exp;
    }
}
