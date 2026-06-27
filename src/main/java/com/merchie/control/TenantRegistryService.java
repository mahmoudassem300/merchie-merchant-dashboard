package com.merchie.control;

import com.merchie.common.error.BusinessException;
import com.merchie.control.repository.TenantRegistryRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolves a store slug / tenant id to its (decrypted) {@link TenantDescriptor},
 * with a short in-memory cache. Redis is intentionally deferred — a single
 * deployment with a small registry does not need it yet.
 *
 * <p>Suspended/inactive tenants are rejected here so neither login nor request
 * routing can reach a disabled merchant's database.
 */
@Service
public class TenantRegistryService {

    private static final Duration TTL = Duration.ofMinutes(5);

    private record Cached(TenantDescriptor descriptor, Instant expiresAt) {
        boolean expired() {
            return Instant.now().isAfter(expiresAt);
        }
    }

    private final TenantRegistryRepository repository;
    private final SecretCipher cipher;
    private final ConcurrentHashMap<String, Cached> bySlug = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Cached> byTenantId = new ConcurrentHashMap<>();

    public TenantRegistryService(TenantRegistryRepository repository, SecretCipher cipher) {
        this.repository = repository;
        this.cipher = cipher;
    }

    /** Resolve at login time from the store slug. Throws if unknown or not active. */
    public TenantDescriptor resolveByStoreSlug(String storeSlug) {
        Cached cached = bySlug.get(storeSlug);
        if (cached != null && !cached.expired()) {
            return requireActive(cached.descriptor());
        }
        TenantDescriptor descriptor = load(repository.findByStoreSlug(storeSlug),
                "Unknown store '" + storeSlug + "'");
        cache(descriptor);
        return requireActive(descriptor);
    }

    /** Resolve at request time from the tenant id carried in the JWT. */
    public TenantDescriptor resolveByTenantId(String tenantId) {
        Cached cached = byTenantId.get(tenantId);
        if (cached != null && !cached.expired()) {
            return requireActive(cached.descriptor());
        }
        TenantDescriptor descriptor = load(repository.findByTenantId(tenantId),
                "Unknown tenant '" + tenantId + "'");
        cache(descriptor);
        return requireActive(descriptor);
    }

    public void evict(TenantDescriptor descriptor) {
        bySlug.remove(descriptor.storeSlug());
        byTenantId.remove(descriptor.tenantId());
    }

    private TenantDescriptor load(Optional<TenantDescriptor> found, String notFoundMessage) {
        TenantDescriptor raw = found.orElseThrow(() -> BusinessException.notFound(notFoundMessage));
        return raw.withDbPassword(cipher.decrypt(raw.dbPassword()));
    }

    private void cache(TenantDescriptor descriptor) {
        Cached entry = new Cached(descriptor, Instant.now().plus(TTL));
        bySlug.put(descriptor.storeSlug(), entry);
        byTenantId.put(descriptor.tenantId(), entry);
    }

    private TenantDescriptor requireActive(TenantDescriptor descriptor) {
        if (!descriptor.isActive()) {
            throw BusinessException.forbidden("TENANT_INACTIVE",
                    "Store is not active (status: " + descriptor.status() + ")");
        }
        return descriptor;
    }
}
