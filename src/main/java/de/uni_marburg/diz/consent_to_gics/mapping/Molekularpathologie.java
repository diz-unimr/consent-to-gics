package de.uni_marburg.diz.consent_to_gics.mapping;

import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.QuestionnaireResponse;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;


@Component("E-EDP62_0005764449")
@Conditional(OnConsentEnabled.class)
public class Molekularpathologie implements IConsentMapper {

    private static final QuestionnaireResponse.QuestionnaireResponseItemComponent MANDATORY_POLICY = new QuestionnaireResponse.QuestionnaireResponseItemComponent()
        .setLinkId("Molekulargenetische_Untersuchung|1.0")
        .setAnswer(List.of(new QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent()
            .setValue(new Coding("urn:oid:2.16.840.1.113883.3.1937.777.24.5.2", "2.16.840.1.113883.3.1937.777.24.5.2.1", "gültig"))));


    public String template() {
        return "Patienteneinwilligung+Molekularpathologie|1.0";
    }

    public String domain() {
        return "molekularpathologie";
    }

    public List<QuestionnaireResponse.QuestionnaireResponseItemComponent> policies(List<String> policies) {
        return Stream.concat(Stream.of(MANDATORY_POLICY),
            policies
                .stream()
                .map(this::parsePolicy)
                .filter(Objects::nonNull)
                .map(p -> new QuestionnaireResponse.QuestionnaireResponseItemComponent()
                    .setLinkId(p.name())
                    .setAnswer(List.of(new QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent()
                        .setValue(p.value()))))
        ).toList();
    }

    public String parsePolicyId(String policyItem) {
        var policyId = policyItem.split("_")[0];
        return switch (policyId) {
            case "custom.RB-consent-Rekontaktierung" -> "Kontaktaufnahme_persoenlich|1.0";
            case "custom.RB-consent-Rekontaktierung-Arzt" -> "Kontaktaufnahme_Arzt|1.0";
            case "custom.RB-consent-Probenverwendung" -> "Auswertung_Projekte|1.0";
            case "custom.RB-consent-Ergebnisauswertung" -> "Auswertung_MTB|1.0";
            default -> null;
        };
    }


}
