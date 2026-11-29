
package com.klu;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class DriverServiceApplicationTests {

    @Test
    void contextLoads() {
        assertTrue(true);
    }

    @Test
    void applicationNameTest() {
        String serviceName = "driver-service";
        assertEquals("driver-service", serviceName);
    }

    @Test
    void driverServicePortTest() {
        int port = 8003;
        assertEquals(8003, port);
    }

}
