package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        if(map.containsKey(key)){
            return true;
        }
        return false;
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if(!isDefined(key)){ throw new ADTException("Key not found"); }
        return map.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if(!isDefined(key)){ throw new ADTException("Key not found"); }
        map.put(key, value);
    }

    @Override
    public synchronized String toString(){
        String out = "";
        for( K key : map.keySet()){
            V value = map.get(key);
            if(value != null){
                out += key.toString() + "=" + value.toString() + "\n";
            }
        }
        return out;
    }

    @Override
    public synchronized void remove(K key) throws ADTException{
        if(!isDefined(key)){ throw new ADTException("Key not found"); }
        map.remove(key);
    }

    @Override
    public synchronized Map<K,V> toMap(){
        return Map.copyOf(map);
    }

    // a new map is enough: the values are never modified, only replaced
    @Override
    public synchronized IDictionary<K, V> copy() {
        var copy = new MyDictionary<K, V>();
        copy.map.putAll(map);
        return copy;
    }
}
