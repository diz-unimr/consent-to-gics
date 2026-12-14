package de.uni_marburg.diz.consent_to_gics;

import ca.uhn.fhir.rest.client.api.IGenericClient;
import ca.uhn.fhir.rest.server.exceptions.UnprocessableEntityException;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.OperationOutcome;
import org.hl7.fhir.r4.model.Parameters;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class FhirClientTests {

    @Test
    void addConsentRecoversOnDuplicate() {
        var mockClient = mock(IGenericClient.class, RETURNS_DEEP_STUBS);
        var expected = new UnprocessableEntityException("Unprocessable Entity");
        expected.setOperationOutcome(
            new OperationOutcome()
                .setIssue(List.of(new OperationOutcome.OperationOutcomeIssueComponent()
                    .setSeverity(OperationOutcome.IssueSeverity.ERROR)
                    .setDiagnostics("signed consent for consent template with name bla blubb already exists")
                    .setCode(OperationOutcome.IssueType.PROCESSING)
                )));

        when(mockClient.operation().onServer().named("addConsent")
            .withParameters(any()).returnResourceType(Bundle.class)
            .execute())
            .thenThrow(expected);
        var fhirClient = new FhirClient(mockClient);

        var response = fhirClient.addConsent("bla", new Parameters());

        assertNull(response);
    }

    @Test
    void addConsentFailsOnWrongDiagnostic() {
        var mockClient = mock(IGenericClient.class, RETURNS_DEEP_STUBS);
        var expected = new UnprocessableEntityException("Unprocessable Entity");
        expected.setOperationOutcome(
            new OperationOutcome()
                .setIssue(List.of(new OperationOutcome.OperationOutcomeIssueComponent()
                    .setSeverity(OperationOutcome.IssueSeverity.ERROR)
                    .setDiagnostics("some other error")
                    .setCode(OperationOutcome.IssueType.PROCESSING)
                )));

        when(mockClient.operation().onServer().named("addConsent")
            .withParameters(any()).returnResourceType(Bundle.class)
            .execute())
            .thenThrow(expected);
        var fhirClient = new FhirClient(mockClient);

        assertThatThrownBy(
            () -> fhirClient.addConsent("bla", new Parameters()))
            .isInstanceOf(RuntimeException.class)
            .hasCauseInstanceOf(UnprocessableEntityException.class)
            .hasRootCauseInstanceOf(UnprocessableEntityException.class)
            .hasRootCauseMessage("Unprocessable Entity");
    }
}
