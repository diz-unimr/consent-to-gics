package de.uni_marburg.diz.consent_to_gics;

import ca.uhn.fhir.rest.client.api.IGenericClient;
import de.uni_marburg.diz.consent_to_gics.configuration.ConsentProperties;
import de.uni_marburg.diz.consent_to_gics.configuration.KafkaConfiguration;
import de.uni_marburg.diz.consent_to_gics.mapping.Mapper;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.TopologyTestDriver;
import org.hl7.fhir.r4.model.Bundle;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
    "consent.in.topic.policies=policies",
    "consent.in.topic.documents=documents",
    "consent.in.filter=E-EDP62_0005764449, E-EDP38_0005764449",
    "consent.out.gics.fhir.baseUrl=http://ths/ttp-fhir/fhir/gics/"
})
public class ProcessorTests {

    @Value("classpath:consent_policies.hl7")
    private Resource hl7Policies;

    @Value("classpath:consent_document.hl7")
    private Resource hl7Document;

    @Value("classpath:consent_protocol.hl7")
    private Resource hl7Protocol;

    @Autowired
    private Mapper mapper;

    @Autowired
    private ConsentProperties props;

    @Autowired
    private KafkaConfiguration kafkaConfig;

    @Test
    public void buildPipelineConfiguresProcessor() throws IOException {

        // mock REST client
        var mockClient = mock(IGenericClient.class, RETURNS_DEEP_STUBS);
        when(mockClient.operation().onServer().named("addConsent")
            .withParameters(any()).returnResourceType(Bundle.class)
            .execute())
            .thenReturn(new Bundle());
        var fhirClient = new FhirClient(mockClient);

        // build stream
        var builder = new StreamsBuilder();
        new Processor(props, kafkaConfig.oruSerde(), kafkaConfig.mdmSerde(), mapper, fhirClient).buildPipeline(builder);

        try (var driver = new TopologyTestDriver(builder.build())) {

            var policiesTopic =
                driver.createInputTopic(props.getIn().getTopic().getPolicies(), new StringSerializer(),
                    new StringSerializer());
            var documentsTopic =
                driver.createInputTopic(props.getIn().getTopic().getDocuments(), new StringSerializer(),
                    new StringSerializer());

            // create input records
            policiesTopic.pipeInput("test", hl7Policies.getContentAsString(StandardCharsets.UTF_8));
            documentsTopic.pipeInput("test", hl7Document.getContentAsString(StandardCharsets.UTF_8));
            documentsTopic.pipeInput("test", hl7Protocol.getContentAsString(StandardCharsets.UTF_8));

            // 'addConsent' operation called
            verify(mockClient, times(1));
        }
    }
}
