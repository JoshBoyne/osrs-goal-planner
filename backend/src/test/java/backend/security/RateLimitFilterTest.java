package backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitFilterTest {

    private static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-13T12:00:00Z");

        void advance(Duration amount) {
            now = now.plus(amount);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private final FilterChain ok = (req, res) -> ((HttpServletResponse) res).setStatus(200);
    private final FilterChain unauthorized = (req, res) -> ((HttpServletResponse) res).setStatus(401);

    private MutableClock clock;
    private RateLimitFilter filter;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        filter = new RateLimitFilter(clock);
    }

    private int call(String forwardedFor, FilterChain chain) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/goals");
        request.addHeader("X-Forwarded-For", forwardedFor);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response.getStatus();
    }

    private void useUpTheRequestLimit(String ip) throws Exception {
        for (int i = 0; i < RateLimitFilter.MAX_REQUESTS_PER_MINUTE; i++) {
            call(ip, ok);
        }
    }

    @Test
    void allowsRequestsUnderTheLimit() throws Exception {
        for (int i = 0; i < RateLimitFilter.MAX_REQUESTS_PER_MINUTE; i++) {
            assertThat(call("1.1.1.1", ok)).isEqualTo(200);
        }
    }

    @Test
    void blocksRequestsOverTheLimit() throws Exception {
        useUpTheRequestLimit("1.1.1.1");

        assertThat(call("1.1.1.1", ok)).isEqualTo(429);
    }

    @Test
    void limitIsPerAddress() throws Exception {
        useUpTheRequestLimit("1.1.1.1");

        assertThat(call("2.2.2.2", ok)).isEqualTo(200);
    }

    @Test
    void limitResetsAfterTheWindow() throws Exception {
        useUpTheRequestLimit("1.1.1.1");
        clock.advance(Duration.ofSeconds(61));

        assertThat(call("1.1.1.1", ok)).isEqualTo(200);
    }

    @Test
    void locksOutAnAddressAfterRepeatedFailedLogins() throws Exception {
        for (int i = 0; i < RateLimitFilter.MAX_FAILED_ATTEMPTS; i++) {
            assertThat(call("3.3.3.3", unauthorized)).isEqualTo(401);
        }

        assertThat(call("3.3.3.3", ok)).isEqualTo(429);
    }

    @Test
    void lockoutEndsAfterFifteenMinutes() throws Exception {
        for (int i = 0; i < RateLimitFilter.MAX_FAILED_ATTEMPTS; i++) {
            call("3.3.3.3", unauthorized);
        }
        clock.advance(Duration.ofMinutes(16));

        assertThat(call("3.3.3.3", ok)).isEqualTo(200);
    }

    @Test
    void lockoutOnlyAffectsTheOffendingAddress() throws Exception {
        for (int i = 0; i < RateLimitFilter.MAX_FAILED_ATTEMPTS; i++) {
            call("3.3.3.3", unauthorized);
        }

        assertThat(call("4.4.4.4", ok)).isEqualTo(200);
    }

    @Test
    void faking_theFirstForwardedAddress_doesNotEvadeTheLimit() throws Exception {
        for (int i = 0; i < RateLimitFilter.MAX_REQUESTS_PER_MINUTE; i++) {
            call("fake-" + i + ", 5.5.5.5", ok);
        }

        assertThat(call("another-fake, 5.5.5.5", ok)).isEqualTo(429);
    }
}