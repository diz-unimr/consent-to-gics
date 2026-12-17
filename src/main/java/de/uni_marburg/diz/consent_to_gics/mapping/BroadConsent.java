package de.uni_marburg.diz.consent_to_gics.mapping;

import org.hl7.fhir.r4.model.QuestionnaireResponse;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component("E-EDP38_0005764449")
@Conditional(OnConsentEnabled.class)
public class BroadConsent implements IConsentMapper {

    public String template() {
        return "MII/Patienteneinwilligung+MII|1.6.m";
    }

    public List<QuestionnaireResponse.QuestionnaireResponseItemComponent> policies(List<String> policies) {
        return policies
            .stream()
            .map(this::parsePolicy)
            .filter(Objects::nonNull)
            .map(p -> new QuestionnaireResponse.QuestionnaireResponseItemComponent()
                .setLinkId(p.name())
                .setAnswer(List.of(new QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent()
                    .setValue(p.value())))).toList();
    }

    public String parsePolicyId(String policyItem) {
        var policyId = policyItem.split("_")[0];
        return switch (policyId) {
            case "custom.Consent-1.1-3" -> "PATDAT_erheben_speichern_nutzen|1.8";
            case "custom.Consent-2.1" -> "KKDAT_retrospektiv_uebertragen_speichern_nutzen|1.8";
            case "custom.Consent-2.2" -> "KKDAT_prospektiv_uebertragen_speichern_nutzen|1.8";
            case "custom.Consent-3.1" -> "BIOMAT_erheben_lagern_nutzen|1.8";
            case "custom.Consent-3.2" -> "BIOMAT_Zusatzentnahme|1.8";
            case "custom.Consent-4.1" -> "Rekontaktierung_Ergaenzungen|1.8";
            case "custom.Consent-4.2" -> "Rekontaktierung_Zusatzbefund|1.9";

            default -> null;
        };
    }
}
