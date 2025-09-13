package com.example.bankcards.support.jpa.type;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * JPA {@link AttributeConverter} implementation for mapping {@link YearMonth}
 * to {@link String} in the database and back.
 * <p>
 * The format used for persistence is {@code yyyy-MM}, e.g. {@code 2025-09}.
 * </p>
 *
 * <p>
 * This converter is marked with {@link Converter#autoApply()} = true,
 * so it will automatically be applied to all entity attributes of type
 * {@link YearMonth}.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Converter(autoApply = true)
public class YearMonthJavaType implements AttributeConverter<YearMonth, String> {

    /**
     * Formatter used to convert {@link YearMonth} values
     * to and from a {@link String}.
     */
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Override
    public String convertToDatabaseColumn(YearMonth yearMonth) {
        if (yearMonth == null) {
            return null;
        }
        return yearMonth.format(FORMATTER);
    }

    @Override
    public YearMonth convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return null;
        }
        return YearMonth.parse(dbData, FORMATTER);
    }
}
