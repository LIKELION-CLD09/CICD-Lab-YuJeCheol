package com.yion.reservation.api.version;

import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Blue-Green 배포 환경의 현재 인스턴스 버전 및 상태 확인 API
 */
@RestController
public class VersionController {

    @Value("${app.version:v1}")
    private String appVersion;

    @Value("${app.color:blue}")
    private String appColor;

    @GetMapping("/api/version")
    public Map<String, Object> version() {
        String hostname = "unknown";
        try {
            hostname = InetAddress.getLocalHost().getHostName();
        } catch (Exception ignored) {
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("version", appVersion);
        response.put("color", appColor);
        response.put("message", "Auto Deployed via GitHub Actions + GHCR + Argo CD!");
        response.put("hostname", hostname);
        response.put("timestamp", LocalDateTime.now().toString());
        return response;
    }
}