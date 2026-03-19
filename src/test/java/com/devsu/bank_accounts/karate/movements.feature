Feature: Movements API

  Background:
    * url 'http://localhost:8091/api'
    * header Content-Type = 'application/json'
    * def testClienteCode = 'CLI001'

    # Create a dedicated account for movement tests
    * def accountPayload =
      """
      {
        "tipoCuenta": "AHORROS",
        "saldoInicial": 5000.00,
        "estado": true,
        "clienteCode": "#(testClienteCode)"
      }
      """
    Given path '/cuentas'
    And request accountPayload
    When method post
    Then status 201
    * def testNumeroCuenta = response.numeroCuenta

    * def uuid = function(){ return java.util.UUID.randomUUID() + '' }

  # ─────────────────────────── CREATE ───────────────────────────────────────────

  Scenario: Create movement - deposit
    * def payload =
      """
      {
        "numeroCuenta": "#(testNumeroCuenta)",
        "valor": 200.00,
        "codeOperation": "#(uuid())"
      }
      """
    Given path '/movimientos'
    And request payload
    When method post
    Then status 201
    And match response.valor == 200.00
    And match response.saldo == '#number'
    And match response.numeroCuenta == testNumeroCuenta
    * def createdId = response.id

  Scenario: Create movement - withdrawal
    * def payload =
      """
      {
        "numeroCuenta": "#(testNumeroCuenta)",
        "valor": -300.00,
        "codeOperation": "#(uuid())"
      }
      """
    Given path '/movimientos'
    And request payload
    When method post
    Then status 201
    And match response.valor == -300.00

  Scenario: Create movement - insufficient balance returns 400
    # Intentar retirar más de lo disponible
    * def payload =
      """
      {
        "numeroCuenta": "#(testNumeroCuenta)",
        "valor": -999999.00,
        "codeOperation": "#(uuid())"
      }
      """
    Given path '/movimientos'
    And request payload
    When method post
    Then status 400
    And match response.message contains 'Saldo'

  Scenario: Create movement - duplicate codeOperation returns 422
    * def dupCode = uuid()
    * def payload =
      """
      {
        "numeroCuenta": "#(testNumeroCuenta)",
        "valor": 10.00,
        "codeOperation": "#(dupCode)"
      }
      """
    # First insert
    Given path '/movimientos'
    And request payload
    When method post
    Then status 201

    # Duplicate
    Given path '/movimientos'
    And request payload
    When method post
    Then status 422

  Scenario: Create movement - validation error missing numeroCuenta
    Given path '/movimientos'
    And request { "valor": 100.00, "codeOperation": "#(uuid())" }
    When method post
    Then status 400

  # ─────────────────────────── READ ────────────────────────────────────────────

  Scenario: Get all movements
    Given path '/movimientos'
    When method get
    Then status 200
    And match response == '#array'

  Scenario: Get movement by id
    # Create one first
    * def payload =
      """
      {
        "numeroCuenta": "#(testNumeroCuenta)",
        "valor": 50.00,
        "codeOperation": "#(uuid())"
      }
      """
    Given path '/movimientos'
    And request payload
    When method post
    Then status 201
    * def movId = response.id

    Given path '/movimientos/' + movId
    When method get
    Then status 200
    And match response.id == movId

  Scenario: Get movement by id - not found
    Given path '/movimientos/999999'
    When method get
    Then status 422

  # ─────────────────────────── UPDATE ──────────────────────────────────────────

  Scenario: Update movement - change valor
    # Create movement
    * def payload =
      """
      {
        "numeroCuenta": "#(testNumeroCuenta)",
        "valor": 100.00,
        "codeOperation": "#(uuid())"
      }
      """
    Given path '/movimientos'
    And request payload
    When method post
    Then status 201
    * def movId = response.id

    # Update valor
    Given path '/movimientos/' + movId
    And request { "valor": 150.00 }
    When method put
    Then status 200
    And match response.valor == 150.00
