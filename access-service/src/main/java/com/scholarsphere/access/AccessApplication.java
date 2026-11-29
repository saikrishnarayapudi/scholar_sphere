package com.scholarsphere.access;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.scholarsphere.access", "com.scholarsphere.common"})
@EnableFeignClients
public class AccessApplication {
    public static void main(String[] args) { SpringApplication.run(AccessApplication.class, args); }
}
