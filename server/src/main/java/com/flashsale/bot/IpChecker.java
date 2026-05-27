// server/src/main/java/com/flashsale/bot/IpChecker.java

package com.flashsale.bot;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Evaluates IP addresses against known malicious subnets, VPNs, and Datacenters.
 */
@Component
public class IpChecker {

    // In a production environment, this would be backed by Redis or an external service (like MaxMind/Cloudflare).
    // Using a ConcurrentHashMap keySet as a high-speed local cache representation.
    private final Set<String> blacklistedIps = ConcurrentHashMap.newKeySet();

    public IpChecker() {
        // Seed with mock botnet IPs
        blacklistedIps.add("192.168.1.100"); // Mock local bot
        blacklistedIps.add("10.0.0.5");      // Mock local bot
    }

    /**
     * Checks if the IP is explicitly blocked.
     */
    public boolean isBlacklisted(String ipAddress) {
        return blacklistedIps.contains(ipAddress);
    }

    /**
     * Identifies if an IP belongs to a known Datacenter/Cloud provider (often indicative of a script).
     */
    public boolean isSuspiciousDatacenterIp(String ipAddress) {
        // Mock logic: block AWS/GCP/DigitalOcean IP ranges.
        // E.g., returning true for specific octets that match cloud providers
        return ipAddress.startsWith("203.0.113."); 
    }
}