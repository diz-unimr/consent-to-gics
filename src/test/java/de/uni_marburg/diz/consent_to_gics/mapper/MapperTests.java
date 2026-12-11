package de.uni_marburg.diz.consent_to_gics.mapper;

import de.uni_marburg.diz.consent_to_gics.mapping.Mapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.Function;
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
            Arguments.of("bla_yes", new Mapper.Policy("blubb", Mapper.YES_ANSWER)),
            Arguments.of("bla_no", new Mapper.Policy("blubb", Mapper.NO_ANSWER))
        );
    }

    private static final Function<String, String> policyParser = p -> "bla".equals(p) ? "blubb" : null;


    @ParameterizedTest
    @MethodSource("parsePolicyTestArgs")
    void parsePolicyTest(String id, Mapper.Policy expected) {
        var actual = Mapper.parsePolicy(id, policyParser);

        assertEquals(expected, actual);
    }

}
