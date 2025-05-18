package com.apps.dku_capstone_1st.model.reportfromML;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.apps.dku_capstone_1st.model.reportfromML.embedded.ResultML;

import lombok.Data;

@Data
@Document(collection = "reportfromML")
public class ReportFromML {
    @Id
    private String _id; // 자동 생성되는 MongoDB ID
    @Field("apk_filename")
    private String apkFilename;
    @Field("ml_result")
    private ResultML resultML; 
}
