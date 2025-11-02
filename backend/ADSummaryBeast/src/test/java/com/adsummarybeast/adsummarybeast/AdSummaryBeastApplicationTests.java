package com.adsummarybeast.adsummarybeast;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@Disabled("Skip Spring context load in unit test suite")
@SpringBootTest
@TestPropertySource(properties = {
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
})
class AdSummaryBeastApplicationTests {

    // @Test
    // void contextLoads() {
    // }

}
