package org.example.mmo_process;

import lombok.Getter;
import lombok.Setter;
import org.example.mmo_process.utils.DetailType;
import org.example.mmo_process.utils.ProcessType;

import java.util.Set;

@Getter
@Setter
public class Process extends Element {
    private int rawDetailsInQueue, processedDetailsInQueue;
    private int totalQueue, maxQueue, failure;
    private double meanQueue;

    private final ProcessType type;

    public Process(String name, double delay, ProcessType type) {
        super(name, delay);
        totalQueue = 0;
        maxQueue = Integer.MAX_VALUE;
        meanQueue = 0.0;
        this.type = type;
    }

    @Override
    public void inAct() {
        if (super.getState() == 0) {
            super.setState(1);
            super.setTnext(super.getTcurr() + super.getDelay());
        }
    }

    @Override
    public void outAct() {
        super.outAct();
        super.setTnext(Double.MAX_VALUE);
        super.setState(0);

        // we already start process this details so by end just send details to next
        Element nextElement = super.selectNextElement();
        if (nextElement instanceof Process nextProcess) {
            nextProcess.increaseDetailInQueue(getProducedDetailType());
        } else if (nextElement instanceof Dispose dispose) {
            dispose.inAct();
        }

        // start new processing if details in queue enough
        if(enoughDetailsForProcessing(this.type.getRequiredDetails())) {
            decreaseDetailInQueue(this.type);
            super.setState(1);
            super.setTnext(super.getTcurr() + super.getDelay());
        }
    }

    private DetailType getProducedDetailType() {
        return switch (this.type) {
            case PREPROCESS, ASSEMBLY -> DetailType.PROCESSED;
            case REGULATION -> DetailType.RAW;
        };
    }

    private boolean enoughDetailsForProcessing(Set<DetailType> requiredDetailsInNextStage) {
        return requiredDetailsInNextStage.stream().allMatch(t ->
                switch (t) {
                    case RAW -> rawDetailsInQueue >= 1;
                    case PROCESSED -> processedDetailsInQueue >= 1;
                }
        );
    }

    private void decreaseDetailInQueue(ProcessType type) {
        type.getRequiredDetails().forEach(d -> {
            totalQueue--;
            if (d == DetailType.RAW)
                rawDetailsInQueue--;
            else if (d == DetailType.PROCESSED){
                processedDetailsInQueue--;
            }
        });

    }

    public void increaseDetailInQueue(DetailType type) {
        if (this.getName().equals("D1_Assembly")) {
            System.out.println("[D1 DEBUG] received " + type
                    + " | RAW=" + rawDetailsInQueue
                    + " PROC=" + processedDetailsInQueue
                    + " state=" + getState());
        }
        if (totalQueue >= maxQueue) {
            failure++;
        }
        else {
            totalQueue++;
            if (type == DetailType.RAW) rawDetailsInQueue++;
            else if (type == DetailType.PROCESSED) processedDetailsInQueue++;

            // start processing if enough
            if (super.getState() == 0 && enoughDetailsForProcessing(this.type.getRequiredDetails())) {
                decreaseDetailInQueue(this.type);
                this.inAct();
            }
        }
    }

    @Override
    public void reset() {
        super.reset();
        rawDetailsInQueue = 0;
        processedDetailsInQueue = 0;
        totalQueue = 0;
        meanQueue = 0.0;
        failure = 0;
    }

    @Override
    public void printInfo() {
        super.printInfo();
        System.out.println("failure = " + this.getFailure());
    }

    @Override
    public void doStatistics(double delta) {
        meanQueue = getMeanQueue() + totalQueue * delta;
    }

    @Override
    public double getDelay() {
        return super.getDelay();
    }
}
