package com.ucunav.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class BackendApplication {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        setSystemProperties("DB_URL", dotenv);
        setSystemProperties("DB_USER", dotenv);
        setSystemProperties("DB_PASSWORD", dotenv);
        setSystemProperties("MAIL_USERNAME", dotenv);
        setSystemProperties("MAIL_APP_PASSWORD", dotenv);
        setSystemProperties("JWT_SECRET", dotenv);
        setSystemProperties("ADMIN_IDENTIFIER", dotenv);
        setSystemProperties("ADMIN_FULL_NAME", dotenv);
        setSystemProperties("ADMIN_EMAIL", dotenv);
        setSystemProperties("ADMIN_PASSWORD", dotenv);
        setSystemProperties("CLOUDINARY_URL", dotenv);
        setSystemProperties("APP_CORS_ALLOWED_ORIGINS", dotenv);
        setSystemProperties("GEMINI_API_KEY", dotenv);

        SpringApplication.run(BackendApplication.class, args);
    }

    public static void setSystemProperties(String key, Dotenv dotenv) {
        String value = dotenv.get(key);

        if(value == null || value.isEmpty()) {
            value = System.getenv(key);
        }

        if(value != null && !value.isEmpty()) {
            System.setProperty(key, value); 
        }
    }
}
