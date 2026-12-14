# rimfrost-template-micro-fe-bff

Mall för en BFF (backend-for-frontend) till en regel-mikrofrontend, byggd på Quarkus och
`rimfrost-framework-bff`. Kopiera den när en ny mikrofrontend behöver en egen BFF. Mallen är ett
exempel, inte en tjänst att bygga vidare på som den är.

Mallen visar:

- **Genererat API-kontrakt.** Controllern implementerar `TemplateBffControllerApi`, som genereras från
  `openapi.yaml` i `rimfrost-template-micro-fe-bff-openapi`. Paths, parametrar, validering och modeller
  kommer därifrån.
- **Iloggning.** Regeltjänsten svarar med `{data, informationsaccess}`. Bara `data` (mappad till
  `GetTaskResponse`) skickas till FE:n, och `informationsaccess` publiceras som iloggning-event via
  `ILogg`. Går eventet inte att publicera svarar BFF:en 500 utan data.
- **Felhantering, Authorization och hälsa** från `rimfrost-framework-bff`: enhetliga felsvar,
  vidarebefordran av `Authorization`-headern till regeltjänsten och readiness mot regeltjänsten.

Krav: [docs/krav.md](docs/krav.md) · Teknisk spec: [docs/teknisk-spec.md](docs/teknisk-spec.md)

## Bygga och köra

```bash
./mvnw -s settings.xml clean verify   # bygg och testa
./mvnw -s settings.xml quarkus:dev    # kör lokalt på port 9009
```

`settings.xml` hämtar Rimfrost-artefakter från GitHub Packages med `GITHUB_ACTOR` och `GITHUB_TOKEN`
(en token med `read:packages`).

| Miljövariabel | Beskrivning | Standard |
|---|---|---|
| `BACKEND_URL` | Regeltjänstens bas-URL, utan avslutande `/` | `http://localhost:8080/regel/bekraftabeslut` |
| `CORS_ORIGINS` | Tillåtna ursprung | `http://localhost:3000,http://localhost:3030` |
| `CORS_ALLOW_CREDENTIALS` | Tillåt cookies cross-origin | `false` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka för iloggning-event | — |
| `MP_MESSAGING_OUTGOING_ILOGG_EVENT_TOPIC` | Topic för iloggning-event | `informationsaccess` |

## Skapa en ny BFF från mallen

En ny BFF behöver två repon: specen (`rimfrost-<namn>-bff-openapi`) och BFF:en (`rimfrost-<namn>-bff`).
Specen kommer först, eftersom BFF:en och FE:n bygger mot en släppt version av den.

### 1. Skapa och släpp bff-openapi-repot

1. Skapa `rimfrost-<namn>-bff-openapi` som kopia av
   [`rimfrost-template-micro-fe-bff-openapi`](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff-openapi).
2. Byt namn på underkatalogerna till `rimfrost-<namn>-bff-openapi-jaxrs-spec` och
   `rimfrost-<namn>-bff-openapi-spec`, och byt samma namn i `settings.gradle` och `build.gradle`.
3. Sätt `description` och `group` i `gradle.properties`, t.ex. `group=se.fk.rimfrost.regel.<namn>.bff`.
   Låt `version=0.0.0` stå kvar, eftersom release-workflowet sätter versionen.
4. Skriv `openapi.yaml`: titel, beskrivning, taggen och modellerna. Taggen ger interfacets namn
   (`<Tagg>Api`), och modellerna hamnar i `<group>.jaxrsspec.controllers.generatedsource.model`.
5. Kör workflowet **Bundle API Release** (`gradle-release.yaml`) från main. Det publicerar
   `rimfrost-<namn>-bff-openapi-jaxrs-spec` i GitHub Packages och sätter en tagg (t.ex. `0.1.0`).
   FE:n genererar sina TypeScript-typer från `openapi.yaml` på samma tagg.

En ändring i API:t görs alltid i specen först: ändra `openapi.yaml`, släpp en ny version och låt
Renovate bumpa versionen i BFF:en och FE:n.

### 2. Skapa BFF-repot

1. Skapa `rimfrost-<namn>-bff` som kopia av det här repot.
2. Byt artefakten i `pom.xml` till `rimfrost-<namn>-bff-openapi-jaxrs-spec` med den släppta versionen,
   och byt `quarkus.index-dependency.*` i `application.properties` till samma artefakt. Utan
   indexeringen hittar Quarkus inte endpoints från interfacet.
3. Låt controllern implementera det nya interfacet (`<Tagg>Api`), med `@ApplicationScoped` och
   `@Path("")` på klassen.
4. Byt `model/Backend*` mot regeltjänstens modeller. Använd helst regeltjänstens
   `-openapi-jaxrs-spec`-artefakt för `data`, som `rimfrost-regel-rtf-manuell-bff` gör, och behåll
   `BackendGetResponse`/`BackendInformationsaccess` för omslaget `{data, informationsaccess}`.
5. Uppdatera `GetTaskResponseMapper` så att bara det FE:n ska visa mappas, och byt `KALLA` i
   `InformationsaccessPublisher` till BFF:ens namn.
6. Byt port, `BACKEND_URL`, container-image-namn i `application.properties`, och kraven i `docs/`.
