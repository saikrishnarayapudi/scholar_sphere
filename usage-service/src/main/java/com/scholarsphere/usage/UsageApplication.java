package com.scholarsphere.usage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.scholarsphere.usage", "com.scholarsphere.common"})
public class UsageApplication {
    public static void main(String[] args) { SpringApplication.run(UsageApplication.class, args); }
}
