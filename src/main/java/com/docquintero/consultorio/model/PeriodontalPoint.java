package com.docquintero.consultorio.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PeriodontalPoint {
    private String position;
    private int ps;
    private int nic;
    private int rec;
    private boolean ss;
    private boolean sup;
}
