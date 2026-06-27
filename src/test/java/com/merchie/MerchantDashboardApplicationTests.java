package com.merchie;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Context smoke test.
 *
 * Note: this starts the full Spring context, which connects to PostgreSQL and
 * runs Flyway. It requires a reachable {@code merchant_dashboard} database; run
 * it with the local database up (see docs/PLAN-02.md "Local run").
 */
@SpringBootTest
class MerchantDashboardApplicationTests {

	@Test
	void contextLoads() {
	}

}
