package com.devsu.bank_accounts.karate;

import com.devsu.bank_accounts.TestcontainersConfig;
import com.intuit.karate.junit5.Karate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
class AccountKarateTest {

    @Karate.Test
    Karate testAccounts() {
        return Karate.run("accounts").relativeTo(getClass());
    }

    @Karate.Test
    Karate testMovements() {
        return Karate.run("movements").relativeTo(getClass());
    }

    @Karate.Test
    Karate testReports() {
        return Karate.run("reports").relativeTo(getClass());
    }
}
