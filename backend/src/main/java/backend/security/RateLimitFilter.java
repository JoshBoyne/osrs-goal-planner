package backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limits the requests per client address and lock outs the addresses that keep
 * failing to log in
 * Runs before Spring security
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilter extends OncePerRequestFilter {

    static final int MAX_REQUESTS_PER_MINUTE = 120;
    static final int MAX_FAILED_ATTEMPTS = 5;
    static final Duration REQUEST_WINDOW = Duration.ofMinutes(1);
    static final Duration LOCKOUT = Duration.ofMinutes(15);
    private static final int MAX_TRACKED_ADDRESSES = 10_000;

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private record Counter(Instant start, int count) {
    }

    private final Clock clock;
    private final Map<String, Counter> requests = new ConcurrentHashMap<>();
    private final Map<String, Counter> failures = new ConcurrentHashMap<>();
    private final Map<String, Instant> lockedUntil = new ConcurrentHashMap<>();

    public RateLimitFilter() {
        this(Clock.systemUTC());
    }

    RateLimitFilter(Clock clock) {
        this.clock = clock;
    }

    public void reset() {
        requests.clear();
        failures.clear();
        lockedUntil.clear();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String ip = clientIp(request);
        Instant now = clock.instant();

        Instant until = lockedUntil.get(ip);
        if (until != null) {
            if (now.isBefore(until)) {
                tooManyRequests(response, "Too many failed attempts. Try again later.");
                return;
            }
            lockedUntil.remove(ip);
            failures.remove(ip);
        }

        if (requests.size() > MAX_TRACKED_ADDRESSES) {
            requests.clear();
        }
        if (count(requests, ip, now, REQUEST_WINDOW) > MAX_REQUESTS_PER_MINUTE) {
            tooManyRequests(response, "Too many requests. Slow down.");
            return;
        }

        chain.doFilter(request, response);

        if (response.getStatus() == HttpServletResponse.SC_UNAUTHORIZED) {
            if (failures.size() > MAX_TRACKED_ADDRESSES) {
                failures.clear();
            }
            if (count(failures, ip, now, LOCKOUT) >= MAX_FAILED_ATTEMPTS) {
                lockedUntil.put(ip, now.plus(LOCKOUT));
                log.warn("Locked out {} for {} minutes after repeated failed logins",
                        ip, LOCKOUT.toMinutes());
            }
        }
    }

    private static int count(Map<String, Counter> map, String ip, Instant now, Duration window) {
        return map.compute(ip, (key, current) ->
                current == null || !now.isBefore(current.start().plus(window))
                        ? new Counter(now, 1)
                        : new Counter(current.start(), current.count() + 1)).count();
    }

    /**
     * Behind teh Elastic beanstalk nginx proxy, the real client is the LAST
     * value of X-Forwarded-For (proxy appends it) so a client cant dodge the
     * limit by sending its own header
     */
    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String[] parts = forwarded.split(",");
            return parts[parts.length - 1].trim();
        }
        return request.getRemoteAddr();
    }

    private static void tooManyRequests(HttpServletResponse response, String message)
            throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        response.setHeader("Retry-After", "60");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}