package com.assignment.bfhl.service.impl;

import com.assignment.bfhl.dto.BfhlRequest;
import com.assignment.bfhl.dto.BfhlResponse;
import com.assignment.bfhl.service.BfhlService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BfhlServiceImpl implements BfhlService {

    // TODO: Replace these placeholder values with your own details
    private static final String USER_ID      = "john_doe_01012000";   // format: firstname_lastname_ddmmyyyy (lowercase)
    private static final String EMAIL        = "john.doe@example.com";
    private static final String ROLL_NUMBER  = "AP21110010000";

    @Override
    public BfhlResponse processData(BfhlRequest request) {

        List<String> data = request.getData();

        List<String> oddNumbers       = new ArrayList<>();
        List<String> evenNumbers      = new ArrayList<>();
        List<String> alphabets        = new ArrayList<>();
        List<String> specialChars     = new ArrayList<>();
        long         numericSum       = 0;

        for (String token : data) {
            if (isNumeric(token)) {
                long value = Long.parseLong(token);
                numericSum += value;
                if (value % 2 == 0) {
                    evenNumbers.add(token);
                } else {
                    oddNumbers.add(token);
                }
            } else if (isAlphabetic(token)) {
                // Store as uppercase
                alphabets.add(token.toUpperCase());
            } else {
                // Everything else is treated as a special character / token
                specialChars.add(token);
            }
        }

        String concatString = buildConcatString(alphabets);

        return BfhlResponse.builder()
                .isSuccess(true)
                .userId(USER_ID)
                .email(EMAIL)
                .rollNumber(ROLL_NUMBER)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialChars)
                .sum(String.valueOf(numericSum))
                .concatString(concatString)
                .build();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if the token represents an integer (positive or
     * negative).  Single-digit strings such as "1" or multi-digit strings
     * such as "334" both qualify.
     */
    boolean isNumeric(String token) {
        if (token == null || token.isEmpty()) return false;
        int start = token.charAt(0) == '-' ? 1 : 0;
        if (start == token.length()) return false;          // bare "-"
        for (int i = start; i < token.length(); i++) {
            if (!Character.isDigit(token.charAt(i))) return false;
        }
        return true;
    }

    /**
     * Returns {@code true} if every character in the token is a letter (A–Z /
     * a–z).  Mixed tokens like "a1" are treated as special characters.
     */
    boolean isAlphabetic(String token) {
        if (token == null || token.isEmpty()) return false;
        for (char c : token.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Builds the concat_string:
     * <ol>
     *   <li>Extract every alphabetic character from all alphabet tokens
     *       (already uppercased at this point).</li>
     *   <li>Reverse the character sequence.</li>
     *   <li>Apply alternating case starting with UPPERCASE
     *       (index 0 → upper, 1 → lower, 2 → upper, …).</li>
     * </ol>
     *
     * <p>Example: alphabets = ["A", "R"] → chars = ['A', 'R'] →
     * reversed = ['R', 'A'] → alternating = "Ra"</p>
     */
    String buildConcatString(List<String> alphabets) {
        // Collect all individual characters from all alphabet tokens
        StringBuilder chars = new StringBuilder();
        for (String token : alphabets) {
            chars.append(token);   // already uppercase
        }

        // Reverse
        chars.reverse();

        // Alternating case: index 0 → upper, 1 → lower, …
        StringBuilder result = new StringBuilder(chars.length());
        for (int i = 0; i < chars.length(); i++) {
            char c = chars.charAt(i);
            result.append(i % 2 == 0
                    ? Character.toUpperCase(c)
                    : Character.toLowerCase(c));
        }

        return result.toString();
    }
}
