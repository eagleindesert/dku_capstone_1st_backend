package com.apps.dku_capstone_1st.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.originreportfromVT.OriginReportFromVT;
import com.apps.dku_capstone_1st.repository.OriginReportFromVTRepo;

import java.util.List;

@Service
public class FinalReportService {

    @Autowired
    private OriginReportFromVTRepo vtOriginReportRepo;

    /**
     * 컬렉션의 모든 문서를 조회합니다.
     */
    //지금은 VtOriginReportRepo에서 findAll()을 사용하여 모든 문서를 가져오고 있지만,
    //필요에 따라 특정 조건을 만족하는 문서만 가져오는 메소드를 추가할 것임.
    public List<OriginReportFromVT> findAllDocuments() {
        return vtOriginReportRepo.findAll();
    }

    public OriginReportFromVT findDocumentById(String id) {
        return vtOriginReportRepo.findById(id).orElse(null);
    }
}