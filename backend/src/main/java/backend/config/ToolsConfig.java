package backend.config;

import com.osrsplanner.tools.CachingHiscoresSource;
import com.osrsplanner.tools.HiscoresClient;
import com.osrsplanner.tools.HiscoresSource;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolsConfig {
    @Bean
    HiscoresSource hiscoresSource(){
        return new CachingHiscoresSource(new HiscoresClient(), Duration.ofMinutes(5));
    }
}
