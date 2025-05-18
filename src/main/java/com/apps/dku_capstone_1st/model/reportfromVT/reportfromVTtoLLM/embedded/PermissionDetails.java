package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.embedded;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
public class PermissionDetails {

    @Field("permission_type")
    private String permissionType;
}
