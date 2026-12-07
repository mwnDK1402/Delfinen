package dk.ek.stud.group8.delfinen.fixture;

import java.util.random.RandomGenerator;

public final class SequentialRandomGenerator implements RandomGenerator {
    long next = 1L;

    @Override
    public long nextLong() {
        return next++;
    }

    @Override
    public int nextInt() {
        return (int)next++;
    }
}
