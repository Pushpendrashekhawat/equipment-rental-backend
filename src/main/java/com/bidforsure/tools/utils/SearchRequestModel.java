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
    private int size=500;

    private String id ="";

    private Date dateFrom;
    private Date dateTo;

    private String keyword="";

    private long categoryId;

    public int getSize() {
        if (size <1 || size >500)
            return  500;
        return size;
    }

    public void setSize(int size) {
        if (size <1 || size >500) this.size = 500;
        this.size = size;
    }
}
