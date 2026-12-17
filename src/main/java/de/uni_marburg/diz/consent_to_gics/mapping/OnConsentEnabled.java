package de.uni_marburg.diz.consent_to_gics.mapping;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.stereotype.Component;

import java.util.Arrays;

public class OnConsentEnabled implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        var prop = context.getEnvironment().getProperty("consent.in.filter", "");
        if (prop.isEmpty()) {
            return false;
        }

        var attributes = metadata.getAnnotationAttributes(Component.class.getName());
        if (attributes == null) {
            return false;
        }

        var name = (String) attributes.get("value");
        if (name == null || name.isEmpty()) {
            return false;
        }

        return Arrays.asList(prop.split("\\s*,\\s*")).contains(name);
    }
}

