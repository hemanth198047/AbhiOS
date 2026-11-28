package com.abhios.config;

import java.util.Map;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

@Component
public class AppInfoContributor implements InfoContributor {

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail(
                "abhios",
                Map.of(
                        "product", "AbhiOS",
                        "phase", "10-complete",
                        "version", "1.0.0",
                        "aiDefault", "deterministic-local (free)",
                        "paidAiRequired", false));
    }
}
