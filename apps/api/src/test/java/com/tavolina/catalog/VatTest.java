package com.tavolina.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class VatTest {

    @Test
    void splitsAnExactAmount() {
        Vat.VatSplit vatSplit = Vat.splitVat(118L, 1800L);
        assertThat(vatSplit.net()).isEqualTo(100L);
        assertThat(vatSplit.vat()).isEqualTo(18L);
    }

    @Test
    void roundsNetHalfUp() {
        Vat.VatSplit vatSplit = Vat.splitVat(250L, 1800L);
        assertThat(vatSplit.net()).isEqualTo(212L);
        assertThat(vatSplit.vat()).isEqualTo(38L);
    }

    @Test
    void mirrorsRefunds() {
        Vat.VatSplit vatSplit = Vat.splitVat(-150L, 1800L);
        assertThat(vatSplit.net()).isEqualTo(-127L);
        assertThat(vatSplit.vat()).isEqualTo(-23L);
    }

    @Test
    void rejectsNegativeVatRate() {
        assertThatThrownBy(() -> Vat.splitVat(100L, -1800L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("-1800");
    }

    private static JsonNode readFixtures() throws IOException {
        return new ObjectMapper().readTree(new File("../../packages/shared/fixtures/vat-cases.json"));
    }

    // Check cases in vat.json
    @ParameterizedTest(name = "{0} cents at {1} bps")
    @MethodSource("lineCases")
    void matchesSharedLineCases(long gross, long bps, long net, long vat) {
        Vat.VatSplit vatSplit = Vat.splitVat(gross, bps);
        assertThat(vatSplit.net()).isEqualTo(net);
        assertThat(vatSplit.vat()).isEqualTo(vat);
    }

    static Stream<Arguments> lineCases() throws IOException {
        JsonNode root = readFixtures();

        List<Arguments> cases = new ArrayList<>();
        for (JsonNode line : root.get("lines")) {
            long gross = line.get("gross").asLong();
            long bps = line.get("bps").asLong();
            long net = line.get("net").asLong();
            long vat = line.get("vat").asLong();

            cases.add(Arguments.of(gross, bps, net, vat));
        }

        return cases.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sumCases")
    void matchesSharedSumCases(String note, List<Vat.VatLine> lines, Map<String, Vat.VatRateTotal> expected) {
        assertThat(Vat.sumByRate(lines)).isEqualTo(expected);
    }

    static Stream<Arguments> sumCases() throws IOException {
        JsonNode root = readFixtures();
        List<Arguments> cases = new ArrayList<>();
        for (JsonNode sum : root.get("sums")) {
            List<Vat.VatLine> lines = new ArrayList<>();
            String note = sum.get("note").asText();
            JsonNode vatLines = sum.get("lines");
            for (JsonNode vatLine : vatLines) {
                long gross = vatLine.get("gross").asLong();
                long bps = vatLine.get("bps").asLong();
                Vat.VatLine line = new Vat.VatLine(gross, bps);
                lines.add(line);
            }
            Map<String, Vat.VatRateTotal> expected = new HashMap<>();
            for (Map.Entry<String, JsonNode> entry : sum.get("byRate").properties()) {
                String entryKey = entry.getKey();
                JsonNode entryValue = entry.getValue();
                long gross = entryValue.get("gross").asLong();
                long net = entryValue.get("net").asLong();
                long vat = entryValue.get("vat").asLong();
                Vat.VatRateTotal vatRateTotal = new Vat.VatRateTotal(gross, net, vat);
                expected.put(entryKey, vatRateTotal);
            }
            cases.add(Arguments.of(note, lines, expected));
        }
        return cases.stream();
    }
}
