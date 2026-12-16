# Teknisk spec — BFF-mall för mikrofrontend (TMBF)

## Översikt

Quarkus-mall för en synkron REST BFF utan egen datalagring. Implementerar det genererade
API-gränssnittet från `rimfrost-template-micro-fe-bff-openapi`, anropar en manuell regeltjänst via
ett REST-klientgränssnitt och publicerar iloggning-event för den information som visas. Avsedd att
kopieras, inte driftsättas som den är.

## Komponentstruktur

```text
src/main/java/se/fk/github/templatebff
├── TemplateBFFController                    # implements TemplateBffControllerApi (genererat)
├── GetTaskResponseMapper                    # Backendens data → genererad GetTaskResponse
├── integration/BackendClient                # REST-klient mot regeltjänsten
├── integration/InformationsaccessPublisher  # Iloggning-event via ILogg (rimfrost-framework-bff)
├── health/HealthCheckProducer               # Readiness mot regeltjänsten
└── model/Backend*                           # Regeltjänstens svar och PATCH-body
```

Felmappning (`GlobalExceptionMapper`), vidarebefordran av `Authorization` och `ILogg` kommer från
`rimfrost-framework-bff`.

## API-specifikationer

Specen ligger i `rimfrost-template-micro-fe-bff-openapi` (`openapi.yaml`). Interfacet
`TemplateBffControllerApi` och modellerna kommer från `-jaxrs-spec`-artefakten.

| Metod | Sökväg | Beskrivning | Anrop mot regeltjänsten |
|---|---|---|---|
| GET | `/api/health` | Egen hälsokontroll | — |
| GET | `/api/task/{handlaggningId}` | Hämta ärendedata (`GetTaskResponse`) och iloggning | `GET /{handlaggningId}` |
| PATCH | `/api/task/{handlaggningId}` | Spara bedömning (`PatchTaskRequest`) | `PATCH /{handlaggningId}` |
| POST | `/api/task/{handlaggningId}/done` | Markera uppgiften som klar | `POST /{handlaggningId}/done` |
| GET | `/api/uppgiftsbeskrivning` | Hämta hjälptext | `GET /utokadUppgiftsbeskrivning` |

Regeltjänsten svarar på `GET /{handlaggningId}` med `{data, informationsaccess}` (FRMM-FR-09.1).
Bara det som mappas till `GetTaskResponse` skickas till FE:n, och samma innehåll loggas som visad
information.

## Kafka-integration

| Kanal | Riktning | Topic | Innehåll |
|---|---|---|---|
| `ilogg-event` | Ut | `informationsaccess` (`MP_MESSAGING_OUTGOING_ILOGG_EVENT_TOPIC`) | `InformationsaccessEvent` via `ILogg` |

Kan eventet inte publiceras svarar BFF:en 500 utan ärendedata (TMBF-FR-03.3). I testerna ersätts
Kafka av `smallrye-in-memory`.

## Konfiguration

| Egenskap | Beskrivning | Standardvärde |
|---|---|---|
| `quarkus.rest-client.backend.url` (`BACKEND_URL`) | Bas-URL till bakomliggande tjänst | `http://localhost:8080/regel/bekraftabeslut` |
| `CORS_ORIGINS` | Tillåtna ursprung för CORS | Lokala mikrofrontend-portar |
| `quarkus.http.port` | Lyssningsport | `9009` |
| `CORS_ALLOW_CREDENTIALS` | Tillåt cookies cross-origin | `false` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka för iloggning-event | — |
| `MP_MESSAGING_OUTGOING_ILOGG_EVENT_TOPIC` | Topic för iloggning-event | `informationsaccess` |

## Liveness

`/api/health` (egen), samt `/q/health` från det delade ramverket.

## Kända begränsningar och framtida arbete

| Begränsning | Föreslagen åtgärd |
|---|---|
| PATCH-bodyn (`BackendPatchRequest`) är ett exempel och matchar inte standard-`BACKEND_URL` (bekraftabeslut kräver även `beslut`) | Byt mot den egna regeltjänstens modell |
| Regeltjänstens data är handskrivna exempelrecords (`model/Backend*`) | Byt mot regeltjänstens `-openapi-jaxrs-spec`-modeller, som `rimfrost-regel-rtf-manuell-bff` gör |
| Behållarens namn/grupp är platshållarvärden som måste bytas ut manuellt | Automatisera eller tydliggör bytet i dokumentationen |
