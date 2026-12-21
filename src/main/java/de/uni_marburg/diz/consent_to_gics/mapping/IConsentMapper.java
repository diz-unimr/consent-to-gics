package de.uni_marburg.diz.consent_to_gics.mapping;

import ca.uhn.hl7v2.HL7Exception;
import de.uni_marburg.diz.consent_to_gics.Consent;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DocumentReference;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Parameters;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Provenance;
import org.hl7.fhir.r4.model.QuestionnaireResponse;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Signature;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.codesystems.DataAbsentReason;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public interface IConsentMapper {

    Coding YES_ANSWER = new Coding("urn:oid:2.16.840.1.113883.3.1937.777.24.5.2", "2.16.840.1.113883.3.1937.777.24.5.2.1", "gültig");
    Coding NO_ANSWER = new Coding("urn:oid:2.16.840.1.113883.3.1937.777.24.5.2", "2.16.840.1.113883.3.1937.777.24.5.2.2", "ungültig");
    Coding CONSENT_SIGNATURE = new Coding("urn:iso-astm:E1762-95:2013", "1.2.840.10065.1.12.1.7", "Consent Signature");
    Coding VERIFICATION_SIGNATURE = new Coding("urn:iso-astm:E1762-95:2013", "1.2.840.10065.1.12.1.5", "Verification Signature");

    String template();

    String domain();

    default Parameters map(Consent consent) throws HL7Exception {
        var params = new Parameters();
        var patient = new Patient()
            .setIdentifier(List.of(new Identifier()
                .setType(new CodeableConcept()
                    .setCoding(List.of(new Coding("http://terminology.hl7.org/CodeSystem/v2-0203", "ANON", "Anonymous identifier"))))
                .setSystem("https://ths-greifswald.de/fhir/gics/identifiers/Patienten-ID")
                .setValue(consent.patientId())));
        patient.setId("1").setMeta(new Meta().setProfile(List.of(new CanonicalType("http://fhir.de/ConsentManagement/StructureDefinition/Patient"))));

        var patientRef = new Reference(String.format("Patient/%s", patient.getId()));

        var questionnaire = new QuestionnaireResponse()
            .setQuestionnaire(String.format("https://ths-greifswald.de/fhir/gics/QuestionnaireComposed/%s/%s", domain(), template()))
            .setStatus(QuestionnaireResponse.QuestionnaireResponseStatus.COMPLETED)
            .setSubject(patientRef)
            .setAuthored(consent.date())
            .setAuthor(patientRef)
            .setSource(patientRef)
            .setItem(policies(consent.policies()).toList());
        questionnaire.setId("2").setLanguage("de");

        var docData = new Base64BinaryType();
        docData.setValueAsString(consent.documentData());
        var docRef = new DocumentReference()
            .setStatus(Enumerations.DocumentReferenceStatus.CURRENT)
            .setSubject(patientRef)
            .setDescription(consent.documentFileName())
            .setContent(List.of(new DocumentReference.DocumentReferenceContentComponent()
                .setAttachment(
                    new Attachment()
                        .setContentType(consent.documentContentType())
                        .setData(docData.getValue())
                ))
            );
        docRef.setId("3").setMeta(new Meta().setProfile(List.of(new CanonicalType("http://fhir.de/ConsentManagement/StructureDefinition/DocumentReference"))));

        var dataAbsent = new Base64BinaryType();
        dataAbsent.setExtension(List.of(
            new Extension(
                "http://hl7.org/fhir/StructureDefinition/data-absent-reason",
                new CodeType(DataAbsentReason.UNSUPPORTED.toCode()))));
        // patient signature
        var consentSignature = new Signature()
            .setType(List.of(CONSENT_SIGNATURE))
            .setWhen(consent.date())
            .setWho(patientRef)
            .setDataElement(dataAbsent);
        consentSignature.setExtension(List.of(
            new Extension()
                .setUrl("http://fhir.de/ConsentManagement/StructureDefinition/SignatureLocation")
                .setValue(new StringType("Marburg"))));

        // informing person signature
        var verificationSignature = new Signature()
            .setType(List.of(VERIFICATION_SIGNATURE))
            .setWhen(consent.date())
            .setWho(new Reference().setDisplay(consent.informingPerson()))
            .setDataElement(dataAbsent);
        verificationSignature.setExtension(List.of(
            new Extension()
                .setUrl("http://fhir.de/ConsentManagement/StructureDefinition/SignatureLocation")
                .setValue(new StringType("Marburg"))));

        var provenance = new Provenance()
            .setTarget(List.of(new Reference(String.format("QuestionnaireResponse/%s", questionnaire.getId()))))
            .setRecorded(consent.date())
            .setAgent(List.of(new Provenance.ProvenanceAgentComponent()
                .setWho(new Reference().setDisplay(consent.sendingApplication()))))
            .setEntity(List.of(new Provenance.ProvenanceEntityComponent()
                .setRole(Provenance.ProvenanceEntityRole.SOURCE)
                .setWhat(new Reference(String.format("DocumentReference/%s", docRef.getId())))))
            .setSignature(List.of(consentSignature, verificationSignature));
        provenance.setMeta(new Meta()
            .setProfile(List.of(new CanonicalType("http://fhir.de/ConsentManagement/StructureDefinition/Provenance"))));

        params.addParameter().setName("patient")
            .setResource(patient);
        params.addParameter().setName("questionnaireResponse")
            .setResource(questionnaire);
        params.addParameter().setName("documentReference")
            .setResource(docRef);
        params.addParameter().setName("domain")
            .setValue(new StringType(domain()));
        params.addParameter().setName("provenance")
            .setResource(provenance);
        return params;
    }

    default Stream<QuestionnaireResponse.QuestionnaireResponseItemComponent> policies(List<String> policies) {
        return
            policies
                .stream()
                .map(this::parsePolicy)
                .filter(Objects::nonNull)
                .map(p -> new QuestionnaireResponse.QuestionnaireResponseItemComponent()
                    .setLinkId(p.name())
                    .setAnswer(List.of(new QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent()
                        .setValue(p.value()))));
    }

    default Policy parsePolicy(String policyItem) {
        if (policyItem == null) {
            return null;
        }
        var parts = policyItem.split("_(?!.*_)", 2);
        if (parts.length != 2) {
            return null;
        }

        var policyName = parsePolicyId(parts[0]);
        var policyValue = switch (parts[1]) {
            case "yes" -> YES_ANSWER;
            case "no" -> NO_ANSWER;
            default -> null;
        };
        if (policyName == null || policyValue == null) {
            return null;
        }
        return new Policy(policyName, policyValue);
    }

    String parsePolicyId(String policyItem);

    record Policy(String name, Coding value) {
    }
}
