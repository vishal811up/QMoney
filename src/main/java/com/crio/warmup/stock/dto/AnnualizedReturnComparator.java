package com.crio.warmup.stock.dto;

import java.util.Comparator;

public class AnnualizedReturnComparator
    implements Comparator<AnnualizedReturn> {

    @Override
    public int compare(AnnualizedReturn a,
                       AnnualizedReturn b) {

        return Double.compare(
            a.getAnnualizedReturn(),
            b.getAnnualizedReturn()
        );
    }
}