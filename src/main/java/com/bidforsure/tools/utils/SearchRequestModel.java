package com.bidforsure.tools.utils;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SearchRequestModel {
    private int start =0;
    private int size=500;

    private String id ="";
    private long userId =0;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd MMM yyyy")
    private LocalDate dateFrom;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd MMM yyyy")
    private LocalDate dateTo;

    private String keyword="";

    private long categoryId;
    private long subcategoryId;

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
