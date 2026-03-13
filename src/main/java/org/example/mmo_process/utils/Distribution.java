package org.example.mmo_process.utils;

public enum Distribution {
    EXP,
    NORM,
    UNIF,
    ERLANG,
    DETERMINISTIC;

    @Override
    public String toString() {
        return this.name();
    }
}

