package de.uni_marburg.diz.consent_to_gics.mapping;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.v25.message.MDM_T02;
import ca.uhn.hl7v2.model.v25.message.ORU_R01;
import de.uni_marburg.diz.consent_to_gics.serde.Hl7Deserializer;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DocumentReference;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Provenance;
import org.hl7.fhir.r4.model.QuestionnaireResponse;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class IConsentMapperTests {

    private static Stream<Arguments> parsePolicyTestArgs() {
        return Stream.of(
            Arguments.of(null, null),
            Arguments.of("", null),
            Arguments.of("_", null),
            Arguments.of("unknown_no", null),
            Arguments.of("bla_unknown", null),
            Arguments.of("bla_yes", new IConsentMapper.Policy("blubb", IConsentMapper.YES_ANSWER)),
            Arguments.of("bla_no", new IConsentMapper.Policy("blubb", IConsentMapper.NO_ANSWER))
        );
    }

    @ParameterizedTest
    @MethodSource("parsePolicyTestArgs")
    void parsePolicyTest(String id, IConsentMapper.Policy expected) {
        var mapper = new TestMapper();
        var actual = mapper.parsePolicy(id);

        assertEquals(expected, actual);
    }

    @Test
    void mapTest() throws HL7Exception {

        var oruMsg = """
            MSH|^~\\&|ECONSENTPRO|THIEME|ECONSENTPRO|THIEME|||ORU^R01||P|2.5|||AL|NE|DEU|UNICODE UTF-8\r
            PID|1||test-pid||||||||||\r
            OBR|1|||E-EDP17_0005764449^BroadConsent Patienteninformation Einwilligungserklärung^LANF\r
            OBX|1|ST|||bla_yes|||||||||
            """;
        var mdmMsg = """
            MSH|^~\\&|ECONSENTPRO|THIEME|||||MDM^T02||P|2.5|||AL|NE|DEU|UNICODE UTF-8\r
            PID|1||test-pid||||||||||\r
            TXA|1||PDF|20261102111111||||||||||||test.pdf|||||\r
            OBX|2|ED|E-EDP17_0005764449^BroadConsent Patienteninformation||application/pdf^Base64^test||||||||||
            """;

        try (var deserializer = new Hl7Deserializer<>()) {
            var oru = (ORU_R01) deserializer.deserialize(null,
                oruMsg.getBytes(StandardCharsets.UTF_8));
            var mdm =
                (MDM_T02) deserializer.deserialize(null,
                    mdmMsg.getBytes(StandardCharsets.UTF_8));

            var consent = new de.uni_marburg.diz.consent_to_gics.Consent(oru, mdm);
            var testMapper = new TestMapper();
            var actual = testMapper.map(consent);

            var patient = (Patient) actual.getParameter("patient").getResource();
            var questionnaire = (QuestionnaireResponse) actual.getParameter("questionnaireResponse").getResource();
            var docRef = (DocumentReference) actual.getParameter("documentReference").getResource();
            var domain = (StringType) actual.getParameter("domain").getValue();
            var provenance = (Provenance) actual.getParameter("provenance").getResource();

            // patient
            assertThat(patient.getIdentifierFirstRep().getValue()).isEqualTo("test-pid");
            // questionnaire
            assertThat(questionnaire)
                .usingRecursiveComparison()
                .comparingOnlyFields("questionnaire", "authored", "item")
                .isEqualTo(new QuestionnaireResponse()
                    .setQuestionnaire("https://ths-greifswald.de/fhir/gics/QuestionnaireComposed/test/test-einwilligung")
                    .setAuthored(Date.from(LocalDateTime.parse("2026-11-02T11:11:11.000").atZone(ZoneId.systemDefault()).toInstant()))
                    .setItem(List.of(new QuestionnaireResponse.QuestionnaireResponseItemComponent(new StringType("blubb"))
                        .addAnswer(new QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent()
                            .setValue(new Coding(
                                "urn:oid:2.16.840.1.113883.3.1937.777.24.5.2",
                                "2.16.840.1.113883.3.1937.777.24.5.2.1",
                                "gültig"))))));
            // documentReference
            assertThat(docRef)
                .usingRecursiveComparison()
                .comparingOnlyFields("description", "content")
                .isEqualTo(new DocumentReference().setDescription("test.pdf")
                    .setContent(List.of(new DocumentReference.DocumentReferenceContentComponent()
                        .setAttachment(new Attachment()
                            .setContentType("application/pdf")
                            .setData(new Base64BinaryType("test").getValue())))));
            // domain
            assertThat(domain.getValue()).isEqualTo("test");
            // provenance
            assertThat(provenance.getAgentFirstRep().getWho().getDisplay()).isEqualTo("ECONSENTPRO");
            assertThat(provenance.getSignature()).hasSize(2);
        }
    }

    static class TestMapper implements IConsentMapper {
        @Override
        public String template() {
            return "test-einwilligung";
        }

        @Override
        public String domain() {
            return "test";
        }

        @Override
        public String parsePolicyId(String policyItem) {
            return "bla".equals(policyItem) ? "blubb" : null;
        }
    }

}
