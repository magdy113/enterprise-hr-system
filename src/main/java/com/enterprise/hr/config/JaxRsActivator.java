package com.enterprise.hr.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api")
public class JaxRsActivator extends Application {
    // تفعيل مسار /api لكل خدمات الـ REST
}