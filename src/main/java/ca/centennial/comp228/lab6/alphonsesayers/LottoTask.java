package ca.centennial.comp228.lab6.alphonsesayers;

import javafx.concurrent.Task;

import java.security.SecureRandom;
import java.util.*;

public class LottoTask extends Task<LottoResult> {

    private final int min;
    private final int max;
    private final int runNumber;
    private final int count;

    public LottoTask(int runNumber, int min, int max, int count) {
        this.runNumber = runNumber;
        this.min = min;
        this.max = max;
        this.count = count;
    }

    @Override
    protected LottoResult call() {
        SecureRandom rnd = new SecureRandom();
        Set<Integer> unique = new HashSet<>();

        // generate unique numbers in [min, max]
        while (unique.size() < count) {
            int n = rnd.nextInt((max - min) + 1) + min;
            unique.add(n);
        }

        // sort them, build result
        List<Integer> sorted = new ArrayList<>(unique);
        Collections.sort(sorted);

        return new LottoResult(runNumber, sorted);
    }
}
