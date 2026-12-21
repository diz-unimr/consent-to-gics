package de.uni_marburg.diz.consent_to_gics.mapping;

import ca.uhn.hl7v2.HL7Exception;
import de.uni_marburg.diz.consent_to_gics.Consent;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Parameters;
import org.springframework.stereotype.Service;

import java.util.Map;


@Slf4j
@Service
public class Mapper {

    private final Map<String, IConsentMapper> mappers;

    public Mapper(Map<String, IConsentMapper> mappers) {
        if (mappers.isEmpty()) {
            throw new IllegalArgumentException("No mappings enabled. Set property 'consent.in.filter' to enable consent template mapping.");
        }
        this.mappers = mappers;
    }

    public boolean hasMapping(String consentTemplateId) {
        return consentTemplateId != null && mappers.containsKey(consentTemplateId);
    }

    public Parameters map(Consent consent) throws HL7Exception {
        var templateId = consent.consentTemplateId();
        if (mappers.containsKey(templateId)) {
            return mappers.get(templateId).map(consent);
        }

        return null;
    }
}
