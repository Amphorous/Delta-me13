package org.hoyo.celestia.loaders.global;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Runs one asset refresh on every boot, so the copies bundled in the jar
 * (honker_meta.json, avatars/ranks/skills/pfps.json) are only a starting point
 * and never stay stale until the next 3-day cron tick. This replaces the old
 * build-time Python sync. Runs in the background through OnDemandAssetRefresh,
 * after AvatarInfoRedisLoader has loaded the bundled copies (see @Order), so
 * fresh data is never overwritten by the bundled data.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "celestia.data.refresh-on-startup", havingValue = "true", matchIfMissing = true)
public class StartupAssetRefresh {

    public static final int ORDER = AvatarInfoRedisLoader.READY_ORDER + 1;

    private final OnDemandAssetRefresh onDemandAssetRefresh;

    @Order(ORDER)
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        onDemandAssetRefresh.requestRefresh("startup");
    }
}
