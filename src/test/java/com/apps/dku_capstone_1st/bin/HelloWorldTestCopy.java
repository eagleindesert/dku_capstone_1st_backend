package com.apps.dku_capstone_1st.bin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
public class HelloWorldTestCopy {
    @Test
    void shouldPrintHelloWorld(CapturedOutput capturedOutput) {
        // 콘솔에 메시지 출력
        System.out.println("hello world");

        // 출력된 내용 검증
        assertThat(capturedOutput.toString()).contains("hello world");
    }
}
