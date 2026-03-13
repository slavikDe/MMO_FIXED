package org.example.mmo_process.old;

import org.example.mmo_process.utils.DetailType;
import org.example.mmo_process.Element;
import org.example.mmo_process.Process;
import org.example.mmo_process.utils.Distribution;

import java.util.Random;

public class CreateOld extends Element {

    private final int batchSize;
    private final double routeProbability;
    private final Random random;

    private org.example.mmo_process.Process preprocess;
    private org.example.mmo_process.Process assembly;

    private int createdDetails = 0;

    public CreateOld(String name, double delay, int batchSize, double routeProbability) {
        super(name, delay);
        this.batchSize = batchSize;
        this.routeProbability = routeProbability;
        this.random = new Random();

        setDistribution(Distribution.EXP);
        setTnext(getDelay());
    }

    @Override
    public void outAct() {
        super.outAct();

        for (int i = 0; i < batchSize; i++) {
            Detail d = new Detail(DetailType.RAW, getTcurr());
            createdDetails++;

            // Передаємо через inAct — єдина точка входу в наступний елемент
            if (random.nextDouble() < routeProbability) {
                preprocess.inAct();
            } else {
                assembly.inAct();
            }
        }

        setTnext(getTcurr() + getDelay());
    }

    @Override
    public void printResult() {
        super.printResult();
        System.out.println(getName() + " created details = " + createdDetails);
        System.out.println("////////////////////////////////////////////////////////////////");
    }

    public void setPreprocess( org.example.mmo_process.Process preprocess) {
        this.preprocess = preprocess;
    }

    public void setAssembly(Process assembly) {
        this.assembly = assembly;
    }

}