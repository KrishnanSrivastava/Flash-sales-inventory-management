// server/src/main/java/com/flashsale/bot/RiskEngine.java

package com.flashsale.bot;

import org.springframework.stereotype.Component;

/**
 * Heuristics engine to calculate a risk score (0-100) for a given request.
 * Scores >= 80 typically result in blocking or CAPTCHA challenges.
 */
@Component
public class RiskEngine {

    /**
     * Calculates risk based on aggregated signals.
     */
    public int calculateRiskScore(boolean isBlacklisted, boolean isDatacenter, int requestCount, int maxRequests, boolean missingUserAgent) {
        int score = 0;

        if (isBlacklisted) {
            return 100; // Immediate block
        }

        if (missingUserAgent) {
            score += 50; // High probability of being a cheap script
        }

        if (isDatacenter) {
            score += 30; // Scripts often run on cheap VPS instances
        }

        // Calculate velocity risk: how close are they to the rate limit?
        if (requestCount > 0 && maxRequests > 0) {
            double velocityRatio = (double) requestCount / maxRequests;
            if (velocityRatio > 0.9) {
                score += 40; // Spammers hitting the limit hard
            } else if (velocityRatio > 0.5) {
                score += 15;
            }
        }

        return Math.min(score, 100);
    }
}