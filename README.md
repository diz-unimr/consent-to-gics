# consent-to-gics

[![MegaLinter](https://github.com/diz-unimr/consent-to-gics/actions/workflows/mega-linter.yml/badge.svg?branch=main)](https://github.com/diz-unimr/consent-to-gics/actions/workflows/mega-linter.yml?query=branch%3Amain) ![java](https://github.com/diz-unimr/consent-to-gics/actions/workflows/build.yml/badge.svg) ![docker](https://github.com/diz-unimr/consent-to-gics/actions/workflows/release.yml/badge.svg) [![codecov](https://codecov.io/gh/diz-unimr/consent-to-gics/graph/badge.svg?token=6vQBSuFCH3)](https://codecov.io/gh/diz-unimr/consent-to-gics)

> Send consent data from Kafka to gICS consent management

This service reads consent data from Kafka topics and maps it to HL7 FHIR and then send it to gICS.

The Kafka consumer reads data in the HL2 v2 format, ORU and MDM for policies and document data respectively. Joining is
performed with the Kafka Streams API and a join window of 5 minutes.

The joined data is then mapped to a FHIR Parameters resource and sent to the FHIR Gateway endpoint with the
`$addConsent` operation.

## <a name="deploy_config"></a> Configuration

The following environment variables can be set:

| Variable                                  | Default                                 | Description                                                           |
|-------------------------------------------|-----------------------------------------|-----------------------------------------------------------------------|
| SPRING_KAFKA_STREAMS_APPLICATIONID        | consent-to-gics                         | Kafka consumer group name                                             |
| BOOTSTRAP_SERVERS                         | localhost:9092                          | Kafka brokers                                                         |
| SECURITY_PROTOCOL                         | PLAINTEXT                               | Kafka communication protocol                                          |
| SPRING_KAFKA_SSL_TRUSTSTORETYPE           | PKCS12                                  | Truststore type                                                       |
| SSL_TRUST_STORE_LOCATION_INTERNAL         | /opt/consent-to-gics/ssl/truststore.p21 | Truststore location                                                   |
| SSL_TRUST_STORE_PASSWORD                  |                                         | Truststore password (if using `SECURITY_PROTOCOL=SSL`)                |
| SPRING_KAFKA_SSL_KEYSTORETYPE             | PKCS12                                  | Keystore type                                                         |
| SSL_KEY_STORE_LOCATION_INTERNAL           | /opt/consent-to-gics/ssl/keystore.p21   | Keystore location                                                     |
| SSL_KEY_STORE_PASSWORD                    |                                         | Keystore password (if using `SECURITY_PROTOCOL=SSL`)                  |
| SSL_TRUST_STORE_PASSWORD                  |                                         | Truststore password (if using `SECURITY_PROTOCOL=SSL`)                |
| CONSENT_IN_TOPIC_POLICIES                 |                                         | Kafka input topic for consent policies                                |
| CONSENT_IN_TOPIC_DOCUMENTS                |                                         | Kafka input topic for consent document data                           |
| CONSENT_IN_FILTER                         | E-EDP62_0005764449                      | Known consent template ids (comma separated) to enable for processing |
| CONSENT_OUT_GICS_FHIR_BASEURL             |                                         | TTP FHIR Gateway base url                                             |
| CONSENT_OUT_GICS_FHIR_AUTH_BASIC_USER     |                                         | TTP FHIR Gateway BasicAuth username                                   |
| CONSENT_OUT_GICS_FHIR_AUTH_BASIC_PASSWORD |                                         | TTP FHIR Gateway BasicAuth password                                   |

Additional application properties can be set by overriding values form
the [application.yaml](src/main/resources/application.yaml) by using environment variables.

### Builds

Available image tags can be found at
the [Container Registry](https://github.com/orgs/diz-unimr/packages?repo_name=consent-to-gics) or under
[Releases](https://github.com/diz-unimr/consent-to-gics/releases).

## License

[AGPL-3.0](https://www.gnu.org/licenses/agpl-3.0.en.html)
