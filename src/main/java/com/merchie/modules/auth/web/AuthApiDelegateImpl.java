package com.merchie.modules.auth.web;

import com.merchie.api.AuthApiDelegate;
import com.merchie.api.model.ForgotPasswordRequest;
import com.merchie.api.model.GetCurrentUser200Response;
import com.merchie.api.model.LogoutRequest;
import com.merchie.api.model.MerchantLoginRequest;
import com.merchie.api.model.MerchantLoginResponse;
import com.merchie.api.model.MerchantLoginResponseData;
import com.merchie.api.model.MerchantProfile;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.RefreshTokenRequest;
import com.merchie.api.model.RefreshTokenResponse;
import com.merchie.api.model.RefreshTokenResponseData;
import com.merchie.api.model.ResetPasswordRequest;
import com.merchie.api.model.StoreBasicInfo;
import com.merchie.control.MerchantAccount;
import com.merchie.control.TenantDescriptor;
import com.merchie.modules.auth.service.AuthService;
import com.merchie.modules.auth.service.AuthService.LoginResult;
import com.merchie.security.AuthenticatedMerchant;
import com.merchie.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

/**
 * Implements the generated {@link AuthApiDelegate}: it maps the HTTP request/response
 * DTOs to and from {@link AuthService}, keeping all auth logic in the service.
 */
@Service
public class AuthApiDelegateImpl implements AuthApiDelegate {

    private final AuthService authService;

    public AuthApiDelegateImpl(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public ResponseEntity<MerchantLoginResponse> merchantLogin(MerchantLoginRequest request) {
        LoginResult result = authService.login(request.getEmail(), request.getPassword(), request.getStoreSlug());
        MerchantLoginResponseData data = new MerchantLoginResponseData()
                .accessToken(result.accessToken())
                .refreshToken(result.refreshToken())
                .user(toProfile(result.account()))
                .store(toStore(result.store()));
        return ResponseEntity.ok(new MerchantLoginResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<RefreshTokenResponse> refreshToken(RefreshTokenRequest request) {
        String accessToken = authService.refresh(request.getRefreshToken());
        RefreshTokenResponseData data = new RefreshTokenResponseData().accessToken(accessToken);
        return ResponseEntity.ok(new RefreshTokenResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<Void> logout(LogoutRequest request) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ModelApiResponse> forgotPassword(ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail(), request.getStoreSlug());
        return ResponseEntity.ok(ok("If an account exists, a password reset link has been sent"));
    }

    @Override
    public ResponseEntity<ModelApiResponse> resetPassword(ResetPasswordRequest request) {
        authService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(ok("Password has been reset"));
    }

    @Override
    public ResponseEntity<GetCurrentUser200Response> getCurrentUser() {
        AuthenticatedMerchant merchant = SecurityUtils.require();
        MerchantProfile profile = new MerchantProfile()
                .id(merchant.accountId())
                .email(merchant.email())
                .fullName(merchant.fullName())
                .role(MerchantProfile.RoleEnum.fromValue(merchant.role()))
                .storeSlug(merchant.storeSlug());
        return ResponseEntity.ok(new GetCurrentUser200Response().success(true).data(profile));
    }

    private MerchantProfile toProfile(MerchantAccount account) {
        return new MerchantProfile()
                .id(account.id())
                .email(account.email())
                .fullName(account.fullName())
                .role(MerchantProfile.RoleEnum.fromValue(account.role()))
                .storeSlug(account.storeSlug());
    }

    private StoreBasicInfo toStore(TenantDescriptor store) {
        return new StoreBasicInfo()
                .slug(store.storeSlug())
                .name(store.storeName())
                .status(store.status());
    }

    private ModelApiResponse ok(String message) {
        return new ModelApiResponse().success(true).message(message).timestamp(OffsetDateTime.now());
    }
}
