package org.example.mmo_process.old;

import lombok.Getter;
import lombok.Setter;
import org.example.mmo_process.utils.DetailType;

@Getter
@Setter
public class Detail {
    private static int nextId = 0;

    private int id;
    private DetailType type;
    private double createTime;
    private double queueEnterTime;

    public Detail(DetailType type, double createTime) {
        this.id = nextId++;
        this.type = type;
        this.createTime = createTime;
    }
}