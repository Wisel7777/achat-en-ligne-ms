package com.groupeisi.company.config;

import org.ehcache.config.builders.*;
import org.ehcache.config.units.MemoryUnit;
import org.ehcache.jsr107.Eh107Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.cache.CacheManager;
import javax.cache.Caching;
import javax.cache.spi.CachingProvider;
import java.time.Duration;

/**
 * ================================================
 * Configuration du Cache (Ehcache + JCache / JSR-107)
 * ================================================
 * Stratégie : cache en mémoire avec TTL
 * 
 * Caches définis :
 *  - "produits"       : liste et objets produits (TTL 10 min)
 *  - "userAccounts"   : comptes utilisateurs (TTL 30 min)
 *  - "achats"         : transactions d'achats (TTL 5 min)
 *  - "ventes"         : transactions de ventes (TTL 5 min)
 *
 * Dans les services, on utilise :
 *  @Cacheable("produits")   → met en cache le résultat
 *  @CacheEvict("produits")  → vide le cache (après modif)
 *  @CachePut("produits")    → met à jour le cache
 * ================================================
 */
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager ehCacheManager() {
        CachingProvider provider = Caching.getCachingProvider();
        CacheManager cacheManager = provider.getCacheManager();

        // Cache "produits" : 500 entrées max, TTL 10 min, heap 10 MB
        createCache(cacheManager, "produits",        Duration.ofMinutes(10), 500L);

        // Cache "userAccounts" : 200 entrées max, TTL 30 min
        createCache(cacheManager, "userAccounts",    Duration.ofMinutes(30), 200L);

        // Cache "achats" : 1000 entrées, TTL 5 min
        createCache(cacheManager, "achats",          Duration.ofMinutes(5),  1000L);

        // Cache "ventes" : 1000 entrées, TTL 5 min
        createCache(cacheManager, "ventes",          Duration.ofMinutes(5),  1000L);

        return cacheManager;
    }

    private void createCache(CacheManager cm, String name, Duration ttl, long maxEntries) {
        var config = CacheConfigurationBuilder
                .newCacheConfigurationBuilder(
                        Object.class,
                        Object.class,
                        ResourcePoolsBuilder
                                .heap(maxEntries)
                                .offheap(10, MemoryUnit.MB)
                )
                .withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(ttl))
                .build();

        cm.createCache(name, Eh107Configuration.fromEhcacheCacheConfiguration(config));
    }
}
