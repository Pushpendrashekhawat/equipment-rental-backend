package com.bidforsure.tools.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SearchRequestModel {
    private int start =0;
    private int size=50;

    private String id ="";

    private Date dateFrom;
    private Date dateTo;

    private String keyword="";

    public int getSize() {
        if (size <1 || size >50)
            return  50;
        return size;
    }

    public void setSize(int size) {
        if (size <1 || size >50) this.size = 50;
        this.size = size;
    }
}
