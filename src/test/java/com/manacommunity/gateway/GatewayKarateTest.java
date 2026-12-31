package com.manacommunity.gateway;

import com.intuit.karate.junit5.Karate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class GatewayKarateTest {

    @LocalServerPort
    private int port;

    @Karate.Test
    Karate gatewayApi() {
        System.setProperty("karate.baseUrl", "http://localhost:" + port);
        return Karate.run("classpath:karate/gateway.feature");
    }
}
