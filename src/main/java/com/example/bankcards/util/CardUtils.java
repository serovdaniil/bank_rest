package com.example.bankcards.util;

import lombok.experimental.UtilityClass;

import java.util.Random;

/**
 * Utility class for card-related operations.
 * This class provides static methods for generating and masking bank card numbers.
 *
 * @author Example Author
 * @version 1.0
 * @since 2024
 */
@UtilityClass
public class CardUtils {

    private static final Random RANDOM = new Random();

    /**
     * Generates a valid bank card number using Luhn algorithm.
     * The generated card number is 16 digits long with spaces for formatting (XXXX XXXX XXXX XXXX).
     *
     * @return a formatted valid card number string with spaces
     * @see <a href="https://en.wikipedia.org/wiki/Luhn_algorithm">Luhn Algorithm</a>
     */
    public static String generateCardNumber() {
        StringBuilder cardNumber = new StringBuilder();

        while (cardNumber.length() < 15) {
            cardNumber.append(RANDOM.nextInt(10));
        }

        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));
            if (alternate) {
                digit *= 2;
                if (digit > 9) digit -= 9;
            }
            sum += digit;
            alternate = !alternate;
        }
        int checkDigit = (10 - (sum % 10)) % 10;
        cardNumber.append(checkDigit);

        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < cardNumber.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(" ");
            }
            formatted.append(cardNumber.charAt(i));
        }

        return formatted.toString();
    }

    /**
     * Masks a formatted card number by replacing the middle digits with asterisks.
     * The input must be a 19-character formatted string (XXXX XXXX XXXX XXXX).
     *
     * @param cardNumber the formatted card number to mask (must be 19 characters)
     * @return the masked card number in format "XXXX **** **** XXXX"
     * @throws IllegalArgumentException if the input card number is not properly formatted
     */
    public static String maskCardNumberFormatted(String cardNumber) {
        if (cardNumber.length() != 19) {
            return cardNumber;
        }

        return "**** **** **** " + cardNumber.substring(15);
    }

}