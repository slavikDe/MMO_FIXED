package org.example.mmo_process.utils;

import lombok.Getter;

import java.util.EnumSet;
import java.util.Set;

@Getter
public enum ProcessType {
    ASSEMBLY(EnumSet.of(DetailType.RAW, DetailType.PROCESSED)),
    PREPROCESS(EnumSet.of(DetailType.RAW)),
    REGULATION(EnumSet.of(DetailType.PROCESSED));

    private final Set<DetailType> requiredDetails;

    ProcessType(Set<DetailType> allowedDetails) {
        this.requiredDetails = allowedDetails;
    }

    public boolean canProcess(DetailType detail) {
        return requiredDetails.contains(detail);
    }

}
