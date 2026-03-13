package org.example.mmo_process;

import java.util.ArrayList;
import java.util.List;

public class Model {
    private final List<Element> elements;
    int event;
    private double tnext, tcurr;

    public Model(List<Element> elements) {
        this.elements = new ArrayList<>(elements);
        tnext = 0.0;
        tcurr = 0.0;
        event = 0;
    }

    public void simulate(double time) {
        while (tcurr < time) {
            tnext = Double.MAX_VALUE;
            for (Element e : elements) {
                if (e.getTnext() < tnext) {
                    tnext = e.getTnext();
                    event = e.getId();
                }
            }
            System.out.println("\nIt's time for event in "
                    +  elements.get(event).getName() + ", time =   " + tnext);
            for (Element e : elements) {
                e.doStatistics(tnext - tcurr);
            }
            tcurr = tnext;
            for (Element e : elements) {
                e.setTcurr(tcurr);
            }
            elements.stream()
                    .filter(e -> e.getId() == event)
                    .findFirst()
                    .ifPresent(Element::outAct);
            for (Element e : elements) {
                if (e.getTnext() == tcurr) {
                    e.outAct();
                }
            }
            printInfo();
        }
        printResult();

    }

    public void reset() {
        elements.forEach(Element::reset);
    }

    public void printResult() {
        System.out.println("\n-------------RESULTS-------------");
        for (Element e : elements) {
            e.printResult();
            if (e instanceof Process p) {
                System.out.println("mean length of queue = " +  p.getMeanQueue() / tcurr
                        + "\nfailure probability  = "
                        + p.getFailure() / (double) p.getQuantity());
            }
        }
    }

    public void printInfo() {
        for (Element e : elements) {
            e.printInfo();
        }
    }
}