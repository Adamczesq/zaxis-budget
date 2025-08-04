package pl.adamczesq.ocrbudget.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Converter
public class StringSetConverter implements AttributeConverter<Set<String>, String> {

    public StringSetConverter() {
    }

    public String convertToDatabaseColumn(Set<String> attribute) {
        return attribute != null && !attribute.isEmpty() ? String.join(",", attribute) : null;
    }

    public Set<String> convertToEntityAttribute(String dbData) {
        return dbData != null && !dbData.trim().isEmpty() ? Arrays.stream(dbData.split(",")).map(String::trim).filter((s) -> {
            return !s.isEmpty();
        }).collect(Collectors.toCollection(LinkedHashSet::new)) : Collections.emptySet();
    }
}