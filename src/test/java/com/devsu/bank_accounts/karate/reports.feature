Feature: Account Statement Report API

  Background:
    * url 'http://localhost:8091/api'
    * header Content-Type = 'application/json'
    * def testClienteCode = 'CLI001'

    # Setup: account + movements so the report has data
    * def accountPayload =
      """
      {
        "tipoCuenta": "AHORROS",
        "saldoInicial": 3000.00,
        "estado": true,
        "clienteCode": "#(testClienteCode)"
      }
      """
    Given path '/cuentas'
    And request accountPayload
    When method post
    Then status 201
    * def reportNumeroCuenta = response.numeroCuenta

    * def uuid = function(){ return java.util.UUID.randomUUID() + '' }

    # Deposit
    Given path '/movimientos'
    And request { "numeroCuenta": "#(reportNumeroCuenta)", "valor": 500.00, "codeOperation": "#(uuid())" }
    When method post
    Then status 201

    # Withdrawal
    Given path '/movimientos'
    And request { "numeroCuenta": "#(reportNumeroCuenta)", "valor": -200.00, "codeOperation": "#(uuid())" }
    When method post
    Then status 201

  # ─────────────────────────── REPORT ──────────────────────────────────────────

  Scenario: Get report - default date range (last 3 days), default pagination
    Given path '/reportes'
    And param clienteCode = testClienteCode
    When method get
    Then status 200
    And match response.page == 0
    And match response.size == 20
    And match response.total == '#number'
    And match response.data == '#array'
    And match each response.data contains
      """
      {
        "fecha": "#string",
        "cliente": "#string",
        "nro_cuenta": "#string",
        "tipo": "#string",
        "saldo_incial": "#number",
        "estado": "#boolean",
        "movimiento": "#number",
        "saldo_disponible": "#number",
        "cod_operacion": "#string"
      }
      """

  Scenario: Get report - custom page size
    Given path '/reportes'
    And param clienteCode = testClienteCode
    And param page = 0
    And param size = 5
    When method get
    Then status 200
    And match response.size == 5

  Scenario: Get report - custom date range
    * def now = java.time.LocalDateTime.now()
    * def start = now.minusDays(7).toString()
    * def end = now.toString()
    Given path '/reportes'
    And param clienteCode = testClienteCode
    And param fechaInicio = start
    And param fechaFin = end
    When method get
    Then status 200
    And match response.data == '#array'

  Scenario: Get report - missing clienteCode returns 400
    Given path '/reportes'
    When method get
    Then status 400

  Scenario: Get report - unknown clienteCode returns 422
    Given path '/reportes'
    And param clienteCode = 'CLIENTE_INEXISTENTE_XYZ'
    When method get
    Then status 422

  Scenario: Get report - results ordered DESC by fecha
    Given path '/reportes'
    And param clienteCode = testClienteCode
    When method get
    Then status 200
    * def data = response.data
    * eval
      """
      if (data.length > 1) {
        for (var i = 0; i < data.length - 1; i++) {
          if (data[i].fecha < data[i+1].fecha) karate.fail('Fechas no ordenadas DESC en posicion ' + i);
        }
      }
      """
