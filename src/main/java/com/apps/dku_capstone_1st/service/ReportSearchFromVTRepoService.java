package com.apps.dku_capstone_1st.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.apps.dku_capstone_1st.repository.ReportFromVTToFERepo;

import java.util.List;

@Service
public class ReportSearchFromVTRepoService {

    @Autowired
    private ReportFromVTToFERepo vtOriginReportRepo;

    /**
     * 컬렉션의 모든 문서를 조회합니다.
     */
    //지금은 VtOriginReportRepo에서 findAll()을 사용하여 모든 문서를 가져오고 있지만,
    //필요에 따라 특정 조건을 만족하는 문서만 가져오는 메소드를 추가할 것임.
    public List<ReportFromVTToFE> findAllDocuments() {
        return vtOriginReportRepo.findAll();
    }

    public ReportFromVTToFE findDocumentById(String id) {
        return vtOriginReportRepo.findById(id).orElse(null);
    }
}