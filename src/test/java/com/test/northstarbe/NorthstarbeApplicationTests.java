package com.test.northstarbe;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("oracle")
@SpringBootTest
class NorthstarbeApplicationTests {

    @Test
    void contextLoads() {
    }

}
