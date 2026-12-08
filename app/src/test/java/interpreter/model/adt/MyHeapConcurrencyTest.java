package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapConcurrencyTest {
    // no two threads get the same address and no allocation is lost
    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        Set<Integer> addresses = ConcurrentHashMap.newKeySet();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> addresses.add(heap.allocate(new IntValue(i)))));
        }   // waits for all the tasks
        assertEquals(10_000, addresses.size());
        assertEquals(addresses, heap.getContent().keySet());
    }
}
