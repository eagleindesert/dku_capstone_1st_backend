package com.apps.dku_capstone_1st.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.apps.dku_capstone_1st.model.ChatLogWithLLM;

@Repository
public interface ChatLogWithLLMRepo extends MongoRepository<ChatLogWithLLM, String> {
    // MongoDB에 대한 CRUD 작업을 수행하는 메소드들을 자동으로 생성합니다.
    // 예를 들어, findById, save, delete 등과 같은 메소드가 자동으로 생성됩니다.
    // 추가적인 쿼리 메소드를 정의할 수 있습니다.
}
