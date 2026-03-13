package org.example.mmo_process;

import org.example.mmo_process.utils.Distribution;
import org.example.mmo_process.utils.ProcessType;

import java.util.List;

public class SimModel {
    private static final double TIME_MODELING = 500000.0;
    private static final int RUNS = 20;
    private static final double CREATE_DELAY = 30.0;
    private static final int BATCH_SIZE = 3;

    private static final double FULL_ROUTE_PROBABILITY = 1.0;
    private static final double CREATE_ROUTE_D2_PROBABILITY = 0.5;
    private static final double CREATE_ROUTE_D1_PROBABILITY = 0.5;

    private static final double PREPROCESS_DELAY = 7.0;
    private static final double ASSEMBLY_DELAY = 6.0;
    private static final double REGULATION_DELAY = 8.0;
    private static final double DEFECT_PROBABILITY = 0.04;

    public static void main(String[] args) {
        // todo : refactor to nextId or lazily load

        Model model = createDefaulModel();
        model.simulate(TIME_MODELING);

        model.reset();
    }

    private static Model createDefaulModel() {
        Create create = new Create("Create", CREATE_DELAY, BATCH_SIZE);

        Process d2 = new Process("D2_Preprocess", PREPROCESS_DELAY, ProcessType.PREPROCESS);
        Process d1 = new Process("D1_Assembly", ASSEMBLY_DELAY, ProcessType.ASSEMBLY);
        Process d3 = new Process("D3_Regulation", REGULATION_DELAY, ProcessType.REGULATION);

        Dispose dispose = new Dispose();

        // set routes
        create.setNextElements(List.of(d1, d2), List.of(CREATE_ROUTE_D2_PROBABILITY, CREATE_ROUTE_D1_PROBABILITY));
        d2.setNextElements(List.of(d1), List.of(FULL_ROUTE_PROBABILITY));
        d1.setNextElements(List.of(d3), List.of(FULL_ROUTE_PROBABILITY));
        d3.setNextElements(List.of(d2, dispose), List.of(DEFECT_PROBABILITY, FULL_ROUTE_PROBABILITY - DEFECT_PROBABILITY));

        // set time delay
        create.setDistribution(Distribution.EXP);
        d1.setDistribution(Distribution.DETERMINISTIC);
        d2.setDistribution(Distribution.DETERMINISTIC);
        d3.setDistribution(Distribution.EXP);

       return new Model(List.of(create, d2, d1, d3, dispose));
    }
}