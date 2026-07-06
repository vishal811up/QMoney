package com.crio.warmup.stock.dto;

import java.util.Comparator;

public class ClosingPriceComparator
        implements Comparator<TotalReturnsDto> {

    @Override
    public int compare(TotalReturnsDto a,
                       TotalReturnsDto b) {

        return Double.compare(
            a.getClosingPrice(),
            b.getClosingPrice()
        );
    }
}