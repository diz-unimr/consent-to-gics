package de.uni_marburg.diz.consent_to_gics.configuration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.validation.annotation.Validated;

@Configuration
@EnableKafkaStreams
@ConfigurationProperties(prefix = "consent")
@Validated
@Getter
@Setter
public class ConsentProperties {

    @Valid
    private In in;
    @Valid
    private Out out;

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Topic {
        @NotBlank
        private String policies;
        @NotBlank
        private String documents;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class In {
        @NotNull
        @Valid
        private Topic topic;
        @NotNull
        private String[] filter;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Out {
        @NotNull
        @Valid
        private Gics gics;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Gics {
        @NotNull
        @Valid
        private Fhir fhir;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Fhir {
        @NotBlank
        private String baseUrl;
        private Auth auth;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Auth {
        private Basic basic;
        private OAuth oauth;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Basic {
        private String user;
        private String password;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class OAuth {
        private String endpoint;
        private String clientId;
        private String clientSecret;
    }
}
