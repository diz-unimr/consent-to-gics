package de.uni_marburg.diz.consent_to_gics;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;

@EmbeddedKafka(partitions = 1, ports = 9092)
@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS,
    properties = {
        "consent.in.topic.policies=policies",
        "consent.in.topic.documents=documents",
        "consent.in.filter=E-EDP62_0005764449",
        "consent.out.gics.fhir.baseUrl=http://localhost/fhir"
    })
public class ApplicationTests {

    @Test
    void contextLoads() {
        assertThat(TimeZone.getDefault()).isEqualTo(
            TimeZone.getTimeZone("Europe/Berlin"));
    }

}
