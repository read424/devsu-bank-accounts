Feature: Accounts CRUD API

  Background:
    * url 'http://localhost:8091/api'
    * header Content-Type = 'application/json'
    # clienteCode must exist in the clientes_mirror table (synced via Kafka)
    * def testClienteCode = 'CLI001'
    * def uniqueNum = function(){ return 'ACC-' + Math.floor(Math.random() * 900000 + 100000) }

  # ─────────────────────────── CREATE ───────────────────────────────────────────

  Scenario: Create account - happy path
    * def payload =
      """
      {
        "tipoCuenta": "AHORROS",
        "saldoInicial": 1500.00,
        "estado": true,
        "clienteCode": "#(testClienteCode)"
      }
      """
    Given path '/cuentas'
    And request payload
    When method post
    Then status 201
    And match response.tipoCuenta == 'AHORROS'
    And match response.saldoInicial == 1500.00
    And match response.estado == true
    And match response.numeroCuenta == '#string'
    * def createdNumeroCuenta = response.numeroCuenta

  Scenario: Create account - validation error missing fields
    Given path '/cuentas'
    And request {}
    When method post
    Then status 400
    And match response.errors != null

  Scenario: Create account - unknown clienteCode returns error
    * def payload =
      """
      {
        "tipoCuenta": "CORRIENTE",
        "saldoInicial": 500.00,
        "estado": true,
        "clienteCode": "CLIENTE_INEXISTENTE_XYZ"
      }
      """
    Given path '/cuentas'
    And request payload
    When method post
    Then status 422

  # ─────────────────────────── READ ────────────────────────────────────────────

  Scenario: Get all accounts
    Given path '/cuentas'
    When method get
    Then status 200
    And match response == '#array'

  Scenario: Get accounts by clienteCode
    Given path '/cuentas'
    And param clienteCode = testClienteCode
    When method get
    Then status 200
    And match response == '#array'

  Scenario: Get account by numeroCuenta
    # Setup: create account first
    * def payload =
      """
      {
        "tipoCuenta": "CORRIENTE",
        "saldoInicial": 800.00,
        "estado": true,
        "clienteCode": "#(testClienteCode)"
      }
      """
    Given path '/cuentas'
    And request payload
    When method post
    Then status 201
    * def numCuenta = response.numeroCuenta

    # Read
    Given path '/cuentas/' + numCuenta
    When method get
    Then status 200
    And match response.numeroCuenta == numCuenta
    And match response.tipoCuenta == 'CORRIENTE'

  Scenario: Get account by numeroCuenta - not found
    Given path '/cuentas/999999-INEXISTENTE'
    When method get
    Then status 422

  # ─────────────────────────── UPDATE ──────────────────────────────────────────

  Scenario: Update account - change tipoCuenta and estado
    # Setup
    * def payload =
      """
      {
        "tipoCuenta": "AHORROS",
        "saldoInicial": 200.00,
        "estado": true,
        "clienteCode": "#(testClienteCode)"
      }
      """
    Given path '/cuentas'
    And request payload
    When method post
    Then status 201
    * def numCuenta = response.numeroCuenta

    # Update
    Given path '/cuentas/' + numCuenta
    And request { "tipoCuenta": "CORRIENTE", "estado": true }
    When method put
    Then status 200
    And match response.tipoCuenta == 'CORRIENTE'

  # ─────────────────────────── DELETE ──────────────────────────────────────────

  Scenario: Delete account - logical delete returns 204
    # Setup
    * def payload =
      """
      {
        "tipoCuenta": "AHORROS",
        "saldoInicial": 100.00,
        "estado": true,
        "clienteCode": "#(testClienteCode)"
      }
      """
    Given path '/cuentas'
    And request payload
    When method post
    Then status 201
    * def numCuenta = response.numeroCuenta

    # Delete
    Given path '/cuentas/' + numCuenta
    When method delete
    Then status 204

    # Verify estado = false
    Given path '/cuentas/' + numCuenta
    When method get
    Then status 200
    And match response.estado == false

  Scenario: Delete account - already inactive returns error
    # Setup + delete
    * def payload =
      """
      {
        "tipoCuenta": "AHORROS",
        "saldoInicial": 50.00,
        "estado": true,
        "clienteCode": "#(testClienteCode)"
      }
      """
    Given path '/cuentas'
    And request payload
    When method post
    Then status 201
    * def numCuenta = response.numeroCuenta

    Given path '/cuentas/' + numCuenta
    When method delete
    Then status 204

    # Second delete should fail
    Given path '/cuentas/' + numCuenta
    When method delete
    Then status 422
