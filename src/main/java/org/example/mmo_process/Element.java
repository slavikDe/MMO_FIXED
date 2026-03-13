package org.example.mmo_process;
import lombok.Getter;
import lombok.Setter;
import org.example.mmo_process.utils.Distribution;
import org.example.mmo_process.utils.FunRand;

import java.util.List;
import java.util.Random;

@Getter
@Setter
public class Element {
    private static int nextId = 0;

    private int id;
    private String name;
    private double tcurr;
    private double tnext;
    private double delayMean;
    private double delayDev;
    private Distribution distribution;
    private int state;
    private int quantity;

    private List<Element> nextElements;
    private List<Double> nextProbabilities;

    private final Random random;

    {
        random = new Random();
        this.id = nextId++;
        this.name = "element" + id;
        this.tcurr = 0.0;
        this.delayMean = 1.0;
        this.delayDev = 0.0;
        this.state = 0;
        this.quantity = 0;
        this.nextElements = null;
        this.tnext = 0.0;
        this.distribution = Distribution.DETERMINISTIC;
    }

    public Element() {
        this.tnext = Double.MAX_VALUE;
        this.distribution = Distribution.EXP;
    }

    public Element(double delay) {
        this.delayMean = delay;
    }

    public Element(String name, double delay) {
        this.name = name;
        this.delayMean = delay;
    }

    protected Element selectNextElement() {
        double randomValue = random.nextDouble();
        double sum = 0;
        for(int index = 0; index < nextElements.size(); index++) {
            sum += nextProbabilities.get(index);
            if (sum >= randomValue)
                return nextElements.get(index);
        }
        throw new RuntimeException("Next elements not synchronized with probabilities");
    }

    public void setNextElements(List<Element> nextElements, List<Double> probabilities) {
        if (probabilities.stream().reduce(0.0, Double::sum) != 1.0) throw new IllegalStateException("Probability sum should be 1. Element name:" + this.name);
        this.nextElements = nextElements;
        this.nextProbabilities = probabilities;
    }

    protected void reset() {
        state = 0;
        quantity = 0;
        tcurr = 0.0;
        tnext = Double.MAX_VALUE;
    }

    public double getDelay() {
        return switch (distribution) {
            case EXP -> FunRand.Exp(delayMean);
            case NORM -> FunRand.Norm(delayMean, delayDev);
            case UNIF -> FunRand.Unif(delayMean, delayDev);
            case ERLANG -> FunRand.Erlang(delayMean, 2);
            default -> delayMean;
        };
    }

    public void inAct() { }

    public void outAct() { quantity++; }

    public void doStatistics(double delta) { }

    public void printInfo() {
        System.out.println(
                name +
                        " state = " + state +
                        " quantity = " + quantity +
                        " tnext = " + tnext
        );
    }

    public void printResult() {
        System.out.println(name + " quantity = " + quantity);
    }
}