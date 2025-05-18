package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.embedded;

import java.util.Map;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
public class AndroGuard {
    @Field("TargetSdkVersion")
    private int tarketSdkVersion;
    
    @Field("permission_details")
    private Map<String, PermissionDetails> permissionDetails;
}
