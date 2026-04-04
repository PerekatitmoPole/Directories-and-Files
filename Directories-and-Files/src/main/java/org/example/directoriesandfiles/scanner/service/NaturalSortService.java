package org.example.directoriesandfiles.scanner.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NaturalSortService implements Comparator<String> {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\d+|\\D+");

    @Override
    public int compare(String left, String right) {
        List<String> leftTokens = tokenize(left);
        List<String> rightTokens = tokenize(right);

        int minSize = Math.min(leftTokens.size(), rightTokens.size());

        for (int i = 0; i < minSize; i++) {
            String leftPart = leftTokens.get(i);
            String rightPart = rightTokens.get(i);

            boolean leftNumber = isNumber(leftPart);
            boolean rightNumber = isNumber(rightPart);

            int result;
            if (leftNumber && rightNumber) {
                result = compareNumericTokens(leftPart, rightPart);
            } else {
                result = compareTextTokens(leftPart, rightPart);
            }

            if (result != 0) {
                return result;
            }
        }

        if (leftTokens.size() != rightTokens.size()) {
            return Integer.compare(leftTokens.size(), rightTokens.size());
        }

        int ignoreCase = left.compareToIgnoreCase(right);
        if (ignoreCase != 0) {
            return ignoreCase;
        }

        return left.compareTo(right);
    }

    private List<String> tokenize(String value) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(value);
        while (matcher.find()) {
            tokens.add(matcher.group());
        }
        return tokens;
    }

    private boolean isNumber(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return !value.isEmpty();
    }

    private int compareNumericTokens(String left, String right) {
        String normalizedLeft = stripLeadingZeros(left);
        String normalizedRight = stripLeadingZeros(right);

        if (normalizedLeft.length() != normalizedRight.length()) {
            return Integer.compare(normalizedLeft.length(), normalizedRight.length());
        }

        int byValue = normalizedLeft.compareTo(normalizedRight);
        if (byValue != 0) {
            return byValue;
        }

        return Integer.compare(left.length(), right.length());
    }

    private int compareTextTokens(String left, String right) {
        int ignoreCase = left.compareToIgnoreCase(right);
        if (ignoreCase != 0) {
            return ignoreCase;
        }
        return left.compareTo(right);
    }

    private String stripLeadingZeros(String value) {
        int index = 0;
        while (index < value.length() - 1 && value.charAt(index) == '0') {
            index++;
        }
        return value.substring(index);
    }
}
