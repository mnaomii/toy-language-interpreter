package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.ArrayList;
import java.util.List;


// used for the output of the program

public class MyList<T> implements IList<T> {
    private final List<T> list = new ArrayList<>();

    @Override
    public synchronized void add(T v) {
        list.add(v);
    }

    @Override
    public synchronized T get(int index) throws ADTException {
        if(index < 0 || index >=  list.size()) throw new ADTException("Index " + index + " out of bounds");
        return list.get(index);
    }

    @Override
    public synchronized int size() {
        return list.size();
    }

    @Override
    public synchronized String toString() {
        String out = "";
        for (T elem : list) {
            out  += elem.toString() + " ";
        }
        return out;
    }

    @Override public synchronized List<T> toList(){
        return List.copyOf(list);
    }
}
