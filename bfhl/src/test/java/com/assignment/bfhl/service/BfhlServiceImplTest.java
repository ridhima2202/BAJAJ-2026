package com.assignment.bfhl.service;

import com.assignment.bfhl.dto.BfhlRequest;
import com.assignment.bfhl.dto.BfhlResponse;
import com.assignment.bfhl.service.impl.BfhlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BfhlServiceImplTest {

    private BfhlServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BfhlServiceImpl();
    }

    // -----------------------------------------------------------------------
    // processData – full integration of the logic
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("processData: sample input [a,1,334,4,R,$] produces correct response")
    void processData_sampleInput() {
        BfhlRequest request = new BfhlRequest();
        request.setData(Arrays.asList("a", "1", "334", "4", "R", "$"));

        BfhlResponse response = service.processData(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getOddNumbers()).containsExactly("1");
        assertThat(response.getEvenNumbers()).containsExactlyInAnyOrder("334", "4");
        assertThat(response.getAlphabets()).containsExactlyInAnyOrder("A", "R");
        assertThat(response.getSpecialCharacters()).containsExactly("$");
        assertThat(response.getSum()).isEqualTo("339");   // 1 + 334 + 4
        // alphabets in order: A, R  →  chars = "AR"  →  reversed = "RA"  →  alternating = "Ra"
        assertThat(response.getConcatString()).isEqualTo("Ra");
    }

    @Test
    @DisplayName("processData: empty data list returns zeroed-out but successful response")
    void processData_emptyData() {
        BfhlRequest request = new BfhlRequest();
        request.setData(Collections.emptyList());

        BfhlResponse response = service.processData(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getOddNumbers()).isEmpty();
        assertThat(response.getEvenNumbers()).isEmpty();
        assertThat(response.getAlphabets()).isEmpty();
        assertThat(response.getSpecialCharacters()).isEmpty();
        assertThat(response.getSum()).isEqualTo("0");
        assertThat(response.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("processData: only numbers, no alphabets or special chars")
    void processData_onlyNumbers() {
        BfhlRequest request = new BfhlRequest();
        request.setData(Arrays.asList("2", "3", "100"));

        BfhlResponse response = service.processData(request);

        assertThat(response.getEvenNumbers()).containsExactlyInAnyOrder("2", "100");
        assertThat(response.getOddNumbers()).containsExactly("3");
        assertThat(response.getAlphabets()).isEmpty();
        assertThat(response.getSpecialCharacters()).isEmpty();
        assertThat(response.getSum()).isEqualTo("105");
        assertThat(response.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("processData: only alphabets, no numbers or special chars")
    void processData_onlyAlphabets() {
        BfhlRequest request = new BfhlRequest();
        request.setData(Arrays.asList("a", "B", "c"));

        BfhlResponse response = service.processData(request);

        assertThat(response.getAlphabets()).containsExactly("A", "B", "C");
        assertThat(response.getOddNumbers()).isEmpty();
        assertThat(response.getEvenNumbers()).isEmpty();
        assertThat(response.getSum()).isEqualTo("0");
        // chars: A,B,C  → reversed: CBA  → alternating: CbA
        assertThat(response.getConcatString()).isEqualTo("CbA");
    }

    @Test
    @DisplayName("processData: special characters only")
    void processData_onlySpecialChars() {
        BfhlRequest request = new BfhlRequest();
        request.setData(Arrays.asList("$", "@", "#"));

        BfhlResponse response = service.processData(request);

        assertThat(response.getSpecialCharacters()).containsExactly("$", "@", "#");
        assertThat(response.getOddNumbers()).isEmpty();
        assertThat(response.getEvenNumbers()).isEmpty();
        assertThat(response.getAlphabets()).isEmpty();
        assertThat(response.getSum()).isEqualTo("0");
        assertThat(response.getConcatString()).isEmpty();
    }

    // -----------------------------------------------------------------------
    // isNumeric
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("isNumeric: valid positive and negative integer strings")
    void isNumeric_validCases() {
        assertThat(service.isNumeric("0")).isTrue();
        assertThat(service.isNumeric("1")).isTrue();
        assertThat(service.isNumeric("334")).isTrue();
        assertThat(service.isNumeric("-5")).isTrue();
    }

    @Test
    @DisplayName("isNumeric: letters, specials and mixed strings return false")
    void isNumeric_invalidCases() {
        assertThat(service.isNumeric("a")).isFalse();
        assertThat(service.isNumeric("$")).isFalse();
        assertThat(service.isNumeric("1a")).isFalse();
        assertThat(service.isNumeric("")).isFalse();
        assertThat(service.isNumeric(null)).isFalse();
    }

    // -----------------------------------------------------------------------
    // isAlphabetic
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("isAlphabetic: pure letter strings return true")
    void isAlphabetic_validCases() {
        assertThat(service.isAlphabetic("a")).isTrue();
        assertThat(service.isAlphabetic("R")).isTrue();
        assertThat(service.isAlphabetic("abc")).isTrue();
    }

    @Test
    @DisplayName("isAlphabetic: mixed and special strings return false")
    void isAlphabetic_invalidCases() {
        assertThat(service.isAlphabetic("a1")).isFalse();
        assertThat(service.isAlphabetic("$")).isFalse();
        assertThat(service.isAlphabetic("")).isFalse();
        assertThat(service.isAlphabetic(null)).isFalse();
    }

    // -----------------------------------------------------------------------
    // buildConcatString
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("buildConcatString: single-character alphabet list")
    void buildConcatString_singleChar() {
        assertThat(service.buildConcatString(List.of("A"))).isEqualTo("A");
    }

    @Test
    @DisplayName("buildConcatString: two characters — reversal then alternating")
    void buildConcatString_twoChars() {
        // A, R → reversed RA → alternating R(upper) a(lower) = "Ra"
        assertThat(service.buildConcatString(Arrays.asList("A", "R"))).isEqualTo("Ra");
    }

    @Test
    @DisplayName("buildConcatString: three characters — reversal then alternating")
    void buildConcatString_threeChars() {
        // A, B, C → reversed CBA → CbA
        assertThat(service.buildConcatString(Arrays.asList("A", "B", "C"))).isEqualTo("CbA");
    }

    @Test
    @DisplayName("buildConcatString: empty list returns empty string")
    void buildConcatString_empty() {
        assertThat(service.buildConcatString(Collections.emptyList())).isEmpty();
    }

    @Test
    @DisplayName("buildConcatString: multi-char alphabet tokens are flattened then reversed")
    void buildConcatString_multiCharTokens() {
        // tokens: "AB", "CD"  → flat chars: A B C D → reversed: D C B A
        // alternating: D(upper) c(lower) B(upper) a(lower) = "DcBa"
        assertThat(service.buildConcatString(Arrays.asList("AB", "CD"))).isEqualTo("DcBa");
    }
}
