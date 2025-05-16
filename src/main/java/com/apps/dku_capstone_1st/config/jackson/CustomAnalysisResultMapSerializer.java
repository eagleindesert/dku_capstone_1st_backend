package com.apps.dku_capstone_1st.config.jackson;

import com.apps.dku_capstone_1st.model.reportfromVTtoLLM.embedded.AnalysisResult;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.util.Map;

public class CustomAnalysisResultMapSerializer extends JsonSerializer<Map<String, AnalysisResult>> {

    @Override
    public void serialize(Map<String, AnalysisResult> valueMap, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (valueMap == null) {
            gen.writeNull();
            return;
        }

        gen.writeStartObject();
        for (Map.Entry<String, AnalysisResult> entry : valueMap.entrySet()) {
            String key = entry.getKey();
            AnalysisResult analysisResult = entry.getValue();

            // AnalysisResult가 null이 아니고, 직렬화 시 비어있지 않을 경우에만 맵에 포함
            if (analysisResult != null && !analysisResult.wouldSerializeAsEmpty()) {
                gen.writeObjectField(key, analysisResult);
            }
        }
        gen.writeEndObject();
    }
}
