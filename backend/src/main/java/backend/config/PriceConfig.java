package backend.config;

import com.osrsplanner.tools.CachingPriceSource;
import com.osrsplanner.tools.PriceClient;
import com.osrsplanner.tools.PriceSource;
import java.time.Clock;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PriceConfig {

    @Bean
    public PriceSource priceSource() {
        return new CachingPriceSource(
                new PriceClient(), Clock.systemUTC(), Duration.ofHours(24), Duration.ofMinutes(5));
    }
}