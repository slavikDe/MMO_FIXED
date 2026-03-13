package org.example.mmo_process;

import lombok.Setter;
import org.example.mmo_process.utils.DetailType;

@Setter
public class Create extends Element{
    private int batchSize;

    public Create(String name, double delay, int batchSize) {
        super(name, delay);
        this.batchSize = batchSize;
    }

    @Override
    public void outAct() {
        super.outAct();
        super.setTnext(super.getTcurr() + super.getDelay());

        for (int i = 0; i < batchSize; i++) {
            Element next = super.selectNextElement();
            if (next instanceof Process p) {
                p.increaseDetailInQueue(DetailType.RAW);
            }
        }
    }
}
