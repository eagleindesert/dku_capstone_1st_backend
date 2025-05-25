package com.apps.dku_capstone_1st.config.jackson;

import com.apps.dku_capstone_1st.model.reportfromVT.shared.AnalysisResult;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;

public class CustomAnalysisResultMapSerializer extends JsonSerializer<Map<String, AnalysisResult>> {

    @Override
    public void serialize(Map<String, AnalysisResult> valueMap, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (valueMap == null) {
            gen.writeNull();
            return;
        }

        // Filter the map to include only entries that are not null and would not serialize as empty.
        Map<String, AnalysisResult> filteredMap = valueMap.entrySet().stream()
                .filter(entry -> {
                    AnalysisResult analysisResult = entry.getValue();
                    return analysisResult != null && !analysisResult.wouldSerializeAsEmpty();
                })
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // If the filtered map is empty, then the original map was effectively empty.
        if (filteredMap.isEmpty()) {
            gen.writeNull(); // Serialize as JSON null
            return;
        }

        // Otherwise, serialize the non-empty filtered map.
        gen.writeStartObject();
        for (Map.Entry<String, AnalysisResult> entry : filteredMap.entrySet()) {
            gen.writeObjectField(entry.getKey(), entry.getValue());
        }
        gen.writeEndObject();
    }
}
