package com.apisouq.backend.features.ratelimit.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "apisouq.ratelimit")
public class RateLimitProperties {


    private Duration quotaSyncInterval = Duration.ofSeconds(60);

    //Extra life of a quota key after the subscription end date
    private Duration quotaTtlMargin = Duration.ofDays(1);
}
