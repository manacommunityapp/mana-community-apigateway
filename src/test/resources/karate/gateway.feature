Feature: API Gateway health, route registry, fallback, and security filters

  Background:
    * url baseUrl

  Scenario: Public gateway endpoints, actuator health, fallback, and unauthenticated guard
    Given path '/actuator/health'
    When method GET
    Then status 200
    And match responseHeaders['X-Correlation-Id'] != null

    Given path '/gateway/health'
    When method GET
    Then status 200

    Given path '/fallback/default'
    When method GET
    Then status 503

    Given path '/api/v1/resident/list'
    When method GET
    Then status 401

    Given path '/gateway/routes/readiness'
    When method GET
    Then match [200, 503] contains responseStatus

    Given path '/gateway/routes/registry'
    When method GET
    Then status 401

    Given path '/api/v99/resident/list'
    When method GET
    Then match [400, 401] contains responseStatus
