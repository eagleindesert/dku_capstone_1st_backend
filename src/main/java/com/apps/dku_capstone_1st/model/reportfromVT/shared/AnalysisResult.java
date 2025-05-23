package com.apps.dku_capstone_1st.model.reportfromVT.shared;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnore; // Import @JsonIgnore
import lombok.Data;

@Data
//@JsonInclude(JsonInclude.Include.NON_NULL) // 현재 NON_NULL로 되어있음
public class AnalysisResult {
    /*
     * private String engineName;
     * private String engineUpdate;
     * private String engineVersion;
     * private String method;
     */
    private String category;
    private String result;

    // Custom getter for the 'category' field
    // This getter will be used by Jackson during serialization.
    public String getCategory() {
        if ("undetected".equals(this.category)) {
            return null; // If category is "undetected", return null to have it excluded
        } else if ("type-unsupported".equals(this.category)) {
            return null; // If category is "type-unsupported", return null
        } else if("failure".equals(this.category)) {
            return null; // If category is "failure", return null
        } else if("timeout".equals(this.category)) {
            return null; // If category is "timeout", return null
        } else if("confirmed-timeout".equals(this.category)) {
            return null; // If category is "confirmed-timeout", return null
        }
        return this.category; // Otherwise, return the actual value
    }

    /**
     * 이 AnalysisResult 인스턴스가 JSON으로 직렬화될 때
     * 빈 객체 ({})로 표현될지 여부를 반환합니다.
     * 
     * @return 비어있다면 true, 아니면 false.
     */
    @JsonIgnore // Jackson이 이 메소드를 프로퍼티로 간주하지 않도록 합니다.
    public boolean wouldSerializeAsEmpty() {
        // getCategory()가 null을 반환하면 (즉, category 필드가 직렬화에서 제외되고)
        // 이 객체는 비어있는 것으로 간주합니다.
        // 현재 AnalysisResult는 @JsonInclude(JsonInclude.Include.NON_NULL)을 사용 중입니다.
        boolean categoryWouldBeExcluded = (getCategory() == null);

        return categoryWouldBeExcluded;
    }
    // Lombok's @Data will still provide setCategory(String category)
    // and all getters/setters for other fields like 'result'.
}