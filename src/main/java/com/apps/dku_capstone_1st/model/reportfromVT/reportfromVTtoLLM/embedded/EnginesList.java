package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.embedded;

import com.apps.dku_capstone_1st.model.reportfromVT.shared.AnalysisResult;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EnginesList {
    @Field("Bkav")
    AnalysisResult bkav;
    // Bkav 필드에 대한 커스텀 getter
    public AnalysisResult getBkav() {
        if (this.bkav != null && this.bkav.wouldSerializeAsEmpty()) {
            return null; // 내용이 비어있다면 null을 반환하여 EnginesList의 NON_EMPTY 규칙에 의해 제외
        }
        return this.bkav;
    }

    @Field("Lionic")
    AnalysisResult lionic;
    @Field("Elastic")
    AnalysisResult elastic;
    @Field("DrWeb")
    AnalysisResult drWeb;
    @Field("MicroWorld-eScan")
    AnalysisResult microWorldEScan;
    @Field("FireEye")
    AnalysisResult fireEye;
    @Field("CAT-QuickHeal")
    AnalysisResult catQuickHeal;
    @Field("Skyhigh")
    AnalysisResult skyhigh;
    @Field("McAfee")
    AnalysisResult mcAfee;
    @Field("Malwarebytes")
    AnalysisResult malwarebytes;
    @Field("VIPRE")
    AnalysisResult vipre;
    @Field("Sangfor")
    AnalysisResult sangfor;
    @Field("Trustlook")
    AnalysisResult trustlook;
    @Field("BitDefender")
    AnalysisResult bitDefender;
    @Field("K7GW")
    AnalysisResult k7GW;
    @Field("K7AntiVirus")
    AnalysisResult k7AntiVirus;
    @Field("BitDefenderTheta")
    AnalysisResult bitDefenderTheta;
    @Field("VirIT")
    AnalysisResult virIT;
    @Field("SymantecMobileInsight")
    AnalysisResult symantecMobileInsight;
    @Field("Symantec")
    AnalysisResult symantec;
    @Field("ESET-NOD32")
    AnalysisResult esetNOD32;
    @Field("TrendMicro-HouseCall")
    AnalysisResult trendMicroHouseCall;
    @Field("Avast")
    AnalysisResult avast;
    @Field("ClamAV")
    AnalysisResult clamAV;
    @Field("Kaspersky")
    AnalysisResult kaspersky;
    @Field("Alibaba")
    AnalysisResult alibaba;
    @Field("NANO-Antivirus")
    AnalysisResult nanoAntivirus;
    @Field("ViRobot")
    AnalysisResult viRobot;
    @Field("Rising")
    AnalysisResult rising;
    @Field("Emsisoft")
    AnalysisResult emsisoft;
    @Field("F-Secure")
    AnalysisResult fSecure;
    @Field("Baidu")
    AnalysisResult baidu;
    @Field("Zillya")
    AnalysisResult zillya;
    @Field("TrendMicro")
    AnalysisResult trendMicro;
    @Field("CMC")
    AnalysisResult cmc;
    @Field("Sophos")
    AnalysisResult sophos;
    @Field("Ikarus")
    AnalysisResult ikarus;
    @Field("GData")
    AnalysisResult gData;
    @Field("Jiangmin")
    AnalysisResult jiangmin;
    @Field("Google")
    AnalysisResult google;
    @Field("Avira")
    AnalysisResult avira;
    @Field("Varist")
    AnalysisResult varist;
    @Field("Antiy-AVL")
    AnalysisResult antiyAVL;
    @Field("Kingsoft")
    AnalysisResult kingsoft;
    @Field("Microsoft")
    AnalysisResult microsoft;
    @Field("Gridinsoft")
    AnalysisResult gridinsoft;
    @Field("Xcitium")
    AnalysisResult xcitium;
    @Field("Arcabit")
    AnalysisResult arcabit;
    @Field("SUPERAntiSpyware")
    AnalysisResult superAntiSpyware;
    @Field("ZoneAlarm")
    AnalysisResult zoneAlarm;
    @Field("Avast-Mobile")
    AnalysisResult avastMobile;
    @Field("Cynet")
    AnalysisResult cynet;
    @Field("BitDefenderFalx")
    AnalysisResult bitDefenderFalx;
    @Field("AhnLab-V3")
    AnalysisResult ahnLabV3;
    @Field("Acronis")
    AnalysisResult acronis;
    @Field("VBA32")
    AnalysisResult vba32;
    @Field("ALYac")
    AnalysisResult alYac;
    @Field("MAX")
    AnalysisResult max;
    @Field("Zoner")
    AnalysisResult zoner;
    @Field("Tencent")
    AnalysisResult tencent;
    @Field("Yandex")
    AnalysisResult yandex;
    @Field("TACHYON")
    AnalysisResult tachyon;
    @Field("MaxSecure")
    AnalysisResult maxSecure;
    @Field("Fortinet")
    AnalysisResult fortinet;
    @Field("AVG")
    AnalysisResult avg;
    @Field("Panda")
    AnalysisResult panda;
    @Field("tehtris")
    AnalysisResult tehtris;
    @Field("DeepInstinct")
    AnalysisResult deepInstinct;
    @Field("Webroot")
    AnalysisResult webroot;
    @Field("APEX")
    AnalysisResult apex;
    @Field("Paloalto")
    AnalysisResult paloalto;
    @Field("Trapmine")
    AnalysisResult trapmine;
    @Field("Cylance")
    AnalysisResult cylance;
    @Field("SentinelOne")
    AnalysisResult sentinelOne;
    @Field("CrowdStrike")
    AnalysisResult crowdStrike;
    @Field("Cybereason")
    AnalysisResult cybereason;
}
