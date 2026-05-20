package br.com.jtech.tasklist;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class StartTasklistTest {

    @Test
    void contextLoads() {
        // verifies the Spring application context boots with the test profile
    }
}
