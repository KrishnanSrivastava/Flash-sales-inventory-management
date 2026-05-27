// server/src/main/java/com/flashsale/service/BotProtectionService.java

package com.flashsale.service;

import com.flashsale.bot.FingerprintService;
import com.flashsale.bot.IpChecker;
import com.flashsale.bot.RateLimiter;
import com.flashsale.bot.RiskEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Orchestrator for the Bot Protection subsystem.
 * Invoked by security filters and critical path controllers (like Queue entry).
 */
@Service
public class BotProtectionService {

    private static final Logger log = LoggerFactory.getLogger(BotProtectionService.class);
    private static final int BLOCK_THRESHOLD = 80;

    private final FingerprintService fingerprintService;
    private final RateLimiter rateLimiter;
    private final IpChecker ipChecker;
    private final RiskEngine riskEngine;

    public BotProtectionService(FingerprintService fingerprintService,
                                RateLimiter rateLimiter,
                                IpChecker ipChecker,
                                RiskEngine riskEngine) {
        this.fingerprintService = fingerprintService;
        this.rateLimiter = rateLimiter;
        this.ipChecker = ipChecker;
        this.riskEngine = riskEngine;
    }

    /**
     * Evaluates the request and determines if it should be blocked.
     * @return true if the request is deemed malicious or exceeds rate limits.
     */
    public boolean isMalicious(String ipAddress, String userAgent) {
        boolean missingUserAgent = (userAgent == null || userAgent.trim().isEmpty());
        String fingerprint = fingerprintService.generateFingerprint(ipAddress, userAgent);

        // 1. Strict Rate Limiting (Fast fail)
        if (!rateLimiter.isAllowed(fingerprint)) {
            log.warn("Rate limit exceeded for fingerprint: {}", fingerprint);
            return true;
        }

        // 2. Fetch current metrics
        int requestCount = rateLimiter.getCurrentRequestCount(fingerprint);
        boolean isBlacklisted = ipChecker.isBlacklisted(ipAddress);
        boolean isDatacenter = ipChecker.isSuspiciousDatacenterIp(ipAddress);

        // 3. Evaluate Risk Score
        int riskScore = riskEngine.calculateRiskScore(
                isBlacklisted, 
                isDatacenter, 
                requestCount, 
                rateLimiter.getMaxRequests(), 
                missingUserAgent
        );

        if (riskScore >= BLOCK_THRESHOLD) {
            log.warn("High risk score ({}) detected for IP: {}", riskScore, ipAddress);
            return true;
        }

        return false;
    }
}