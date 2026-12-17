package de.uni_marburg.diz.consent_to_gics.mapping;

import org.hl7.fhir.r4.model.QuestionnaireResponse;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MapperTests {

    private static Stream<Arguments> parsePolicyTestArgs() {
        return Stream.of(
            Arguments.of(null, null),
            Arguments.of("", null),
            Arguments.of("_", null),
            Arguments.of("unknown_no", null),
            Arguments.of("bla_unknown", null),
            Arguments.of("bla_yes", new Mapper.Policy("blubb", IConsentMapper.YES_ANSWER)),
            Arguments.of("bla_no", new Mapper.Policy("blubb", IConsentMapper.NO_ANSWER))
        );
    }


    @ParameterizedTest
    @MethodSource("parsePolicyTestArgs")
    void parsePolicyTest(String id, Mapper.Policy expected) {
        var mapper = new TestMapper();
        var actual = mapper.parsePolicy(id);

        assertEquals(expected, actual);
    }

    static class TestMapper implements IConsentMapper {
        @Override
        public String template() {
            return "";
        }

        @Override
        public List<QuestionnaireResponse.QuestionnaireResponseItemComponent> policies(List<String> policies) {
            return List.of();
        }

        @Override
        public String parsePolicyId(String policyItem) {
            return "bla".equals(policyItem) ? "blubb" : null;
        }
    }

}
