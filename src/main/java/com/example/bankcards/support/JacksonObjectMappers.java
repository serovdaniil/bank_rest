package com.example.bankcards.support;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;
import lombok.experimental.UtilityClass;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.io.IOException;

/**
 * Utility class providing preconfigured {@link ObjectMapper} instances
 * with stricter deserialization rules for enhanced data safety.
 * <p>
 * These mappers can be used for scenarios where you want to enforce
 * strict JSON parsing rules, such as rejecting unknown properties,
 * preventing scalar coercion, and disallowing automatic type conversions.
 * </p>
 *
 * <p><b>Key features:</b></p>
 * <ul>
 *     <li>Strict duplicate field detection</li>
 *     <li>Failure on unknown properties</li>
 *     <li>No coercion of scalars to strings</li>
 *     <li>Strict deserialization of {@link String} values only from actual JSON strings</li>
 * </ul>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@UtilityClass
public class JacksonObjectMappers {

    /**
     * Creates a strict {@link ObjectMapper} configured with the following rules:
     * <ul>
     *     <li>Dates written as ISO-8601 instead of timestamps</li>
     *     <li>No scalar coercion (e.g., numbers/booleans won't be converted into strings automatically)</li>
     *     <li>Fails on:
     *         <ul>
     *             <li>Duplicate fields</li>
     *             <li>Trailing tokens</li>
     *             <li>Unknown properties</li>
     *             <li>Duplicate keys in JSON tree</li>
     *         </ul>
     *     </li>
     *     <li>Strict {@link String} deserialization</li>
     * </ul>
     *
     * @return configured {@link ObjectMapper}
     */
    public static ObjectMapper defaultStrict() {
        return new Jackson2ObjectMapperBuilder()

                .featuresToDisable(
                        SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                        MapperFeature.ALLOW_COERCION_OF_SCALARS
                )

                .featuresToEnable(
                        JsonParser.Feature.STRICT_DUPLICATE_DETECTION,
                        DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY
                )

                .deserializerByType(String.class, new StrictStringDeserializer())

                .build();
    }

    /**
     * Custom strict {@link String} deserializer that prevents coercion from
     * non-string JSON tokens (e.g., numbers or booleans).
     * <p>
     * Only accepts JSON string tokens, otherwise delegates to
     * {@link DeserializationContext#handleUnexpectedToken}.
     * </p>
     */
    private static class StrictStringDeserializer extends StringDeserializer {

        /**
         * Deserializes a JSON value into a {@link String}, enforcing strict token validation.
         *
         * @param p    the JSON parser
         * @param ctxt the deserialization context
         * @return the deserialized string
         * @throws IOException if JSON parsing fails
         */
        @Override
        public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {

            // Prevent type coercion — only allow actual string tokens
            if (!p.hasToken(JsonToken.VALUE_STRING)) {
                return (String) ctxt.handleUnexpectedToken(_valueClass, p);
            }

            return super.deserialize(p, ctxt);
        }
    }

}
