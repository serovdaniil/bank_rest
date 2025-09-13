package com.example.bankcards.support.jpa;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.repository.query.EscapeCharacter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Utility class providing helper methods for building reusable and complex
 * JPA {@link Predicate} expressions.
 * <p>
 * This class simplifies construction of case-insensitive queries,
 * comparison predicates, and multi-field text search predicates
 * with automatic escaping.
 * </p>
 *
 * <p><b>Usage example:</b></p>
 * <pre>{@code
 * Predicate predicate = JpaPredicates.containsAllWords(cb, "bank card", root.get("title"), root.get("description"));
 * }</pre>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@UtilityClass
public class JpaPredicates {

    /**
     * Creates a case-insensitive {@code LIKE} predicate with an explicit escape character.
     *
     * @param cb         criteria builder
     * @param x          expression to match against
     * @param pattern    pattern expression
     * @param escapeChar escape character expression
     * @return case-insensitive LIKE predicate
     */
    public static Predicate ilike(CriteriaBuilder cb,
                                  Expression<String> x,
                                  Expression<String> pattern,
                                  Expression<Character> escapeChar) {
        return cb.like(cb.lower(x), cb.lower(pattern), escapeChar);
    }

    /**
     * Creates a case-insensitive {@code LIKE} predicate that checks if the given value
     * is contained within the provided expression.
     *
     * @param cb    criteria builder
     * @param x     expression to search
     * @param value the value to check for
     * @return predicate representing case-insensitive containment
     */
    public static Predicate contains(CriteriaBuilder cb, Expression<String> x, String value) {
        EscapeCharacter escapeCharacter = EscapeCharacter.DEFAULT;

        return ilike(
                cb,
                x,
                cb.literal(createContainsLikePattern(escapeCharacter, value)),
                cb.literal(escapeCharacter.getEscapeCharacter())
        );
    }

    /**
     * Creates a predicate that checks if all words in the given text
     * are contained within at least one of the specified fields.
     * <p>
     * The text is split into tokens by whitespace. Each token must match
     * one of the fields (case-insensitive).
     * </p>
     *
     * @param cb     criteria builder
     * @param text   input text containing words to search for
     * @param fields expressions to check against
     * @return predicate requiring all words to be found in at least one field
     */
    @SafeVarargs
    public static Predicate containsAllWords(CriteriaBuilder cb, String text, Expression<String>... fields) {
        if (text == null || text.isEmpty()) {
            return cb.conjunction();
        }

        Predicate result = cb.conjunction();

        Set<String> words = Arrays
                .stream(text.split("\\s+"))
                .collect(Collectors.toSet());

        for (String token : words) {
            Predicate[] fieldsPredicates = Arrays.stream(fields)
                    .map(field -> contains(cb, field, token))
                    .toArray(Predicate[]::new);

            result = cb.and(result, cb.or(fieldsPredicates));
        }

        return result;
    }

    /**
     * Creates a LIKE pattern string for "contains" queries,
     * with proper escaping applied.
     *
     * @param escapeCharacter escape character to use
     * @param value           the value to escape
     * @return LIKE pattern in the form {@code %value%}
     */
    private static String createContainsLikePattern(EscapeCharacter escapeCharacter, String value) {
        return '%' + escapeCharacter.escape(value) + '%';
    }
}
