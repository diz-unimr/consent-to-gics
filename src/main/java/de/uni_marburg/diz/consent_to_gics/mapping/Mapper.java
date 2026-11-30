package de.uni_marburg.diz.consent_to_gics.mapping;

import ca.uhn.hl7v2.HL7Exception;
import de.uni_marburg.diz.consent_to_gics.Consent;
import de.uni_marburg.diz.consent_to_gics.configuration.ConsentProperties;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Parameters;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Service
public class Mapper {

    private final ConcurrentHashMap<String, MapFunction<Consent, Parameters>> mappings = new ConcurrentHashMap<>();

    public static final Coding YES_ANSWER = new Coding("urn:oid:2.16.840.1.113883.3.1937.777.24.5.2", "2.16.840.1.113883.3.1937.777.24.5.2.1", "gültig");
    public static final Coding NO_ANSWER = new Coding("urn:oid:2.16.840.1.113883.3.1937.777.24.5.2", "2.16.840.1.113883.3.1937.777.24.5.2.2", "ungültig");
    public static final Coding CONSENT_SIGNATURE = new Coding("urn:iso-astm:E1762-95:2013", "1.2.840.10065.1.12.1.7", "Consent Signature");
    public static final Coding VERIFICATION_SIGNATURE = new Coding("urn:iso-astm:E1762-95:2013", "1.2.840.10065.1.12.1.5", "Verification Signature");

    public Mapper(ConsentProperties properties) {
        // supported
        var supported = new HashMap<String, MapFunction<Consent, Parameters>>();
        supported.put("E-EDP62_0005764449", Molekularpathologie::map);

        // enabled
        for (String enabled : properties.getIn().getFilter()) {
            var mapping = supported.get(enabled);
            if (mapping != null) {
                mappings.put(enabled, mapping);
            }
        }

        if (mappings.isEmpty()) {
            throw new IllegalArgumentException("No mappings enabled. Set property 'consent.in.filter' to enable consent template mapping.");
        }
    }

    public boolean hasMapping(String consentTemplateId) {
        return mappings.containsKey(consentTemplateId);
    }

    public Parameters map(Consent consent) throws HL7Exception {
        var templateId = consent.consentTemplateId();
        if (mappings.containsKey(templateId)) {
            return mappings.get(templateId).apply(consent);
        }

        return null;
    }

    public static Coding parsePolicyValue(String policyItem) {
        var policyValue = policyItem.split("_")[1];
        return switch (policyValue) {
            case "yes" -> YES_ANSWER;
            case "no" -> NO_ANSWER;
            default -> throw new IllegalArgumentException(String.format("Unexpected policy value: %s", policyValue));
        };
    }
}

@FunctionalInterface
interface MapFunction<T, R> {
    R apply(T t) throws HL7Exception;
}
