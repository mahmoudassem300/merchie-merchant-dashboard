package com.merchie.modules.analytics.web;

import com.merchie.api.MerchantAnalyticsApiDelegate;
import com.merchie.api.model.GetMerchantAnalyticsOverview200Response;
import com.merchie.api.model.GetMerchantRevenueChart200Response;
import com.merchie.api.model.GetRecentOrders200Response;
import com.merchie.api.model.GetTopProducts200Response;
import com.merchie.modules.analytics.service.MerchantAnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * Implements the generated {@link MerchantAnalyticsApiDelegate}, mapping the
 * dashboard endpoints to {@link MerchantAnalyticsService}. Read-only; every response
 * is wrapped in the {@code {success, data}} envelope the contract specifies.
 */
@Service
public class MerchantAnalyticsApiDelegateImpl implements MerchantAnalyticsApiDelegate {

    private final MerchantAnalyticsService analytics;

    public MerchantAnalyticsApiDelegateImpl(MerchantAnalyticsService analytics) {
        this.analytics = analytics;
    }

    @Override
    public ResponseEntity<GetMerchantAnalyticsOverview200Response> getMerchantAnalyticsOverview(String period) {
        return ResponseEntity.ok(new GetMerchantAnalyticsOverview200Response()
                .success(true).data(analytics.overview()));
    }

    @Override
    public ResponseEntity<GetMerchantRevenueChart200Response> getMerchantRevenueChart(String period,
                                                                                      Boolean compareWithPrevious) {
        return ResponseEntity.ok(new GetMerchantRevenueChart200Response()
                .success(true)
                .data(analytics.revenueChart(period, Boolean.TRUE.equals(compareWithPrevious))));
    }

    @Override
    public ResponseEntity<GetTopProducts200Response> getTopProducts(String period, Integer limit) {
        return ResponseEntity.ok(new GetTopProducts200Response()
                .success(true).data(analytics.topProducts(period, limit != null ? limit : 5)));
    }

    @Override
    public ResponseEntity<GetRecentOrders200Response> getRecentOrders() {
        return ResponseEntity.ok(new GetRecentOrders200Response()
                .success(true).data(analytics.recentOrders()));
    }
}
