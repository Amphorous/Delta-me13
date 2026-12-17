package org.hoyo.celestia.loaders.global;

import org.junit.jupiter.api.Test;
import org.springframework.core.annotation.Order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class StartupAssetRefreshTest {

    @Test
    void requestsOneRefreshWhenTheAppIsReady() {
        OnDemandAssetRefresh onDemand = mock(OnDemandAssetRefresh.class);

        new StartupAssetRefresh(onDemand).onApplicationReady();

        verify(onDemand).requestRefresh(anyString());
    }

    @Test
    void runsAfterTheBundledAssetsAreLoaded() throws Exception {
        int bundledLoad = AvatarInfoRedisLoader.class
                .getMethod("onApplicationReady").getAnnotation(Order.class).value();
        int startupRefresh = StartupAssetRefresh.class
                .getMethod("onApplicationReady").getAnnotation(Order.class).value();

        assertThat(startupRefresh).isGreaterThan(bundledLoad);
    }
}
