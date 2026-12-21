package de.uni_marburg.diz.consent_to_gics.mapping;

import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

@Component("E-EDP38_0005764449")
@Conditional(OnConsentEnabled.class)
public class BroadConsent implements IConsentMapper {

    public String template() {
        return "Patienteneinwilligung+MII|1.6.m";
    }

    public String domain() {
        return "MII";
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
