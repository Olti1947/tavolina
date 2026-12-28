package com.tavolina.catalog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.experimental.UtilityClass;

/*
 * This file matches vat.ts from the frontend, if they drift calculations fail.
 * */

@UtilityClass
public class Vat {

    public record VatSplit(long net, long vat) {}

    public record VatLine(long gross, long bps) {}

    public record VatRateTotal(long gross, long net, long vat) {}

    /**
     * Splits a VAT-inclusive amount: net = round_half_up(gross * 10000 / (10000 + bps)), vat = gross - net.
     * Integer math only. Negative amounts round symmetrically (half away from zero).
     * Call it once per VAT rate total (see sumByRate), not per line.
     */
    public VatSplit splitVat(long gross, long bps) {
        if (bps < 0) {
            throw new IllegalArgumentException("VAT rate must be non-negative integer basis points, got " + bps);
        }
        long d = 10000 + bps;
        long absNet = (2 * Math.abs(gross) * 10000 + d) / (2 * d);
        long net = Long.signum(gross) * absNet;
        return new VatSplit(net, gross - net);
    }

    public Map<String, VatRateTotal> sumByRate(List<VatLine> lines) {
        Map<Long, Long> grossByRate = new HashMap<>();
        for (VatLine line : lines) {
            grossByRate.put(line.bps(), (grossByRate.getOrDefault(line.bps(), 0L) + line.gross()));
        }
        Map<String, VatRateTotal> totals = new HashMap<>();
        for (Map.Entry<Long, Long> entry : grossByRate.entrySet()) {
            Long bps = entry.getKey();
            Long gross = entry.getValue();

            VatSplit split = splitVat(gross, bps);

            totals.put(String.valueOf(bps), new VatRateTotal(gross, split.net(), split.vat()));
        }
        return totals;
    }
}
