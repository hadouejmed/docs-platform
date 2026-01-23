package com.mh.documentplatform.domain.validator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public final class MapConverter {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private MapConverter() {}

    @SuppressWarnings("unchecked")
    public static Map<String, Object> toMap(JsonNode node) {
        return objectMapper.convertValue(node, Map.class);
    }
}
