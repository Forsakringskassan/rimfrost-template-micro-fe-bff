package se.fk.github.templatebff;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.spi.Connector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.fk.rimfrost.informationsaccess.InformationsaccessEvent;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(WireMockTestResource.class)
class TemplateBFFControllerTest
{
   static final String TEST_ID = "550e8400-e29b-41d4-a716-446655440000";
   static final String UPPGIFT_ID = "8a2b3c4d-5e6f-4a1b-8c2d-3e4f5a6b7c8d";
   static final String REGEL_ID = "a11f3429-3a6b-4389-ba1c-c2747b0fb45b";
   static final String ANVANDARE_TYP_ID = "9b1e4f2a-6c3d-4e8b-a7f5-2d0c1b9e8a36";
   static final String ERSATTNING_ID = "aabb1122-0000-0000-0000-000000000001";

   // The regeltjänst wraps its data together with informationsaccess data (FRMM-FR-09.1).
   // personnummer is not part of the BFF's response, so it must neither reach the frontend nor be logged as shown.
   static final String TASK_BODY = """
         {
           "data": {
             "handlaggning_id": "%s",
             "kund": { "fornamn": "Anna", "efternamn": "Svensson", "personnummer": "19900101-1234" }
           },
           "informationsaccess": {
             "uppgiftId": "%s",
             "regelId": "%s",
             "regelVersion": "1",
             "anvandare": { "typId": "%s", "varde": "H123456" }
           }
         }
         """.formatted(TEST_ID, UPPGIFT_ID, REGEL_ID, ANVANDARE_TYP_ID);

   @Inject
   @Connector("smallrye-in-memory")
   InMemoryConnector inMemoryConnector;

   @BeforeEach
   void setUp()
   {
      WireMockTestResource.getServer().resetAll();
      inMemoryConnector.sink("ilogg-event").clear();
   }

   @Test
   @DisplayName("TMBF-FR-01.5: Egen hälsokontroll svarar med status och tidpunkt")
   void health_returns200WithStatusOk()
   {
      given()
            .when()
            .get("/api/health")
            .then()
            .statusCode(200)
            .body("status", equalTo("ok"))
            .body("timestamp", notNullValue());
   }

   @Test
   @DisplayName("TMBF-FR-01.1, TMBF-FR-03.1: Ärendedata hämtas och bara data skickas till FE:n")
   void getTask_returnsOnlyMappedData()
   {
      stubTask(TASK_BODY);

      given()
            .header("Authorization", "Bearer test-token")
            .when()
            .get("/api/task/" + TEST_ID)
            .then()
            .statusCode(200)
            .body("handlaggningId", equalTo(TEST_ID))
            .body("kund.fornamn", equalTo("Anna"))
            .body("kund.efternamn", equalTo("Svensson"))
            .body("kund.personnummer", nullValue())
            .body("data", nullValue())
            .body("informationsaccess", nullValue());
   }

   @Test
   @DisplayName("TMBF-FR-03.2: Hämtad ärendedata ger ett iloggning-event med informationsaccess och visad information")
   @SuppressWarnings("unchecked")
   void getTask_publishesInformationsaccessEvent()
   {
      stubTask(TASK_BODY);

      given()
            .header("Authorization", "Bearer test-token")
            .when()
            .get("/api/task/" + TEST_ID)
            .then()
            .statusCode(200);

      var received = inMemoryConnector.<InformationsaccessEvent> sink("ilogg-event").received();
      assertEquals(1, received.size());
      var event = received.get(0).getPayload();
      assertEquals(TEST_ID, event.getHandlaggningId());
      assertEquals(UPPGIFT_ID, event.getUppgiftId());
      assertEquals(REGEL_ID, event.getRegelId());
      assertEquals("1", event.getRegelVersion());
      assertEquals(ANVANDARE_TYP_ID, event.getAnvandare().getTypId());
      assertEquals("H123456", event.getAnvandare().getVarde());
      var kund = (Map<String, Object>) event.getVisadInformation().get("kund");
      assertEquals("Anna", kund.get("fornamn"));
      assertFalse(kund.containsKey("personnummer"));
   }

   @Test
   @DisplayName("TMBF-FR-03.2: Varje hämtning ger ett eget event")
   void getTask_publishesEventWithUniqueIdPerCall()
   {
      stubTask(TASK_BODY);

      given().get("/api/task/" + TEST_ID).then().statusCode(200);
      given().get("/api/task/" + TEST_ID).then().statusCode(200);

      var received = inMemoryConnector.<InformationsaccessEvent> sink("ilogg-event").received();
      assertEquals(2, received.size());
      assertNotEquals(received.get(0).getPayload().getId(), received.get(1).getPayload().getId());
   }

   @Test
   @DisplayName("TMBF-FR-03.3: Saknas informationsaccess i backendens svar returneras fel utan ärendedata")
   void getTask_returns500WithoutData_whenInformationsaccessMissing()
   {
      stubTask("""
            { "data": { "handlaggning_id": "%s", "kund": { "fornamn": "Anna" } } }
            """.formatted(TEST_ID));

      given()
            .when()
            .get("/api/task/" + TEST_ID)
            .then()
            .statusCode(500)
            .body("error", equalTo("Internal server error"))
            .body("kund", nullValue());

      assertTrue(inMemoryConnector.sink("ilogg-event").received().isEmpty());
   }

   @Test
   @DisplayName("TMBF-FR-03.3: Saknas data i backendens svar returneras fel utan event")
   void getTask_returns500WithoutEvent_whenDataMissing()
   {
      stubTask("""
            {
              "informationsaccess": {
                "uppgiftId": "%s",
                "regelId": "%s",
                "regelVersion": "1",
                "anvandare": { "typId": "%s", "varde": "H123456" }
              }
            }
            """.formatted(UPPGIFT_ID, REGEL_ID, ANVANDARE_TYP_ID));

      given()
            .when()
            .get("/api/task/" + TEST_ID)
            .then()
            .statusCode(500)
            .body("error", equalTo("Internal server error"))
            .body("kund", nullValue());

      assertTrue(inMemoryConnector.sink("ilogg-event").received().isEmpty());
   }

   @Test
   @DisplayName("TMBF-FR-02.2: Ogiltigt UUID som handlaggningId ger 404 utan anrop till backend")
   void getTask_returns404_whenHandlaggningIdIsNotUuid()
   {
      given()
            .when()
            .get("/api/task/inte-ett-uuid")
            .then()
            .statusCode(404)
            .body("error", notNullValue());

      WireMockTestResource.getServer().verify(0, getRequestedFor(anyUrl()));
   }

   @Test
   @DisplayName("TMBF-FR-02.1: Fel från backend mappas till ett enhetligt felsvar utan event")
   void getTask_returns500_whenBackendFails()
   {
      WireMockTestResource.getServer().stubFor(get(urlEqualTo("/" + TEST_ID))
            .willReturn(aResponse().withStatus(500)));

      given()
            .when()
            .get("/api/task/" + TEST_ID)
            .then()
            .statusCode(500)
            .body("error", equalTo("Upstream error"));

      assertTrue(inMemoryConnector.sink("ilogg-event").received().isEmpty());
   }

   @Test
   @DisplayName("TMBF-FR-01.2: Bedömningen skickas till backend")
   void patchTask_returns204_andSendsBodyToBackend()
   {
      WireMockTestResource.getServer().stubFor(patch(urlEqualTo("/" + TEST_ID))
            .willReturn(aResponse().withStatus(200)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"ersattningId\": \"%s\", \"beslutsutfall\": \"JA\"}".formatted(ERSATTNING_ID))
            .when()
            .patch("/api/task/" + TEST_ID)
            .then()
            .statusCode(204);

      WireMockTestResource.getServer().verify(patchRequestedFor(urlEqualTo("/" + TEST_ID))
            .withRequestBody(equalToJson("""
                  { "ersattningar": [ { "ersattning_id": "%s", "beslutsutfall": "JA" } ] }
                  """.formatted(ERSATTNING_ID))));
   }

   @Test
   @DisplayName("TMBF-FR-02.2: Ogiltig indata ger 400 utan anrop till backend")
   void patchTask_returns400_whenBeslutsutfallMissing()
   {
      given()
            .contentType(ContentType.JSON)
            .body("{\"ersattningId\": \"%s\"}".formatted(ERSATTNING_ID))
            .when()
            .patch("/api/task/" + TEST_ID)
            .then()
            .statusCode(400);

      WireMockTestResource.getServer().verify(0, patchRequestedFor(anyUrl()));
   }

   @Test
   @DisplayName("TMBF-FR-02.1: Fel från backend vid uppdatering mappas till ett enhetligt felsvar")
   void patchTask_returns500_whenBackendFails()
   {
      WireMockTestResource.getServer().stubFor(patch(urlEqualTo("/" + TEST_ID))
            .willReturn(aResponse().withStatus(500)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"ersattningId\": \"%s\", \"beslutsutfall\": \"NEJ\"}".formatted(ERSATTNING_ID))
            .when()
            .patch("/api/task/" + TEST_ID)
            .then()
            .statusCode(500)
            .body("error", equalTo("Upstream error"));
   }

   @Test
   @DisplayName("TMBF-FR-01.3, TMBF-FR-01.4, TMBF-NFR-02.1: Klar-markering vidarebefordrar Authorization oförändrad")
   void taskDone_returns204_andForwardsAuthorization()
   {
      WireMockTestResource.getServer().stubFor(post(urlEqualTo("/" + TEST_ID + "/done"))
            .willReturn(aResponse().withStatus(204)));

      given()
            .header("Authorization", "Bearer test-token")
            .when()
            .post("/api/task/" + TEST_ID + "/done")
            .then()
            .statusCode(204);

      WireMockTestResource.getServer().verify(postRequestedFor(urlEqualTo("/" + TEST_ID + "/done"))
            .withHeader("Authorization", com.github.tomakehurst.wiremock.client.WireMock.equalTo("Bearer test-token")));
   }

   @Test
   @DisplayName("TMBF-FR-02.1: Backendens 401 vid klar-markering skickas vidare")
   void taskDone_returns401_whenBackendRejectsToken()
   {
      WireMockTestResource.getServer().stubFor(post(urlEqualTo("/" + TEST_ID + "/done"))
            .willReturn(aResponse().withStatus(401)));

      given()
            .when()
            .post("/api/task/" + TEST_ID + "/done")
            .then()
            .statusCode(401);
   }

   @Test
   @DisplayName("TMBF-FR-02.1: Fel från backend vid klar-markering mappas till ett enhetligt felsvar")
   void taskDone_returns500_whenBackendFails()
   {
      WireMockTestResource.getServer().stubFor(post(urlEqualTo("/" + TEST_ID + "/done"))
            .willReturn(aResponse().withStatus(500)));

      given()
            .header("Authorization", "Bearer test-token")
            .when()
            .post("/api/task/" + TEST_ID + "/done")
            .then()
            .statusCode(500)
            .body("error", equalTo("Upstream error"));
   }

   @Test
   @DisplayName("TMBF-FR-03.4: Uppgiftsbeskrivningen hämtas utan iloggning-event")
   void getUppgiftsbeskrivning_returnsDataWithoutEvent()
   {
      WireMockTestResource.getServer().stubFor(get(urlEqualTo("/utokadUppgiftsbeskrivning"))
            .willReturn(aResponse()
                  .withHeader("Content-Type", "application/json")
                  .withBody("{\"beskrivning\": \"Kontrollera ersättningsberäkning\"}")));

      given()
            .when()
            .get("/api/uppgiftsbeskrivning")
            .then()
            .statusCode(200)
            .body("beskrivning", equalTo("Kontrollera ersättningsberäkning"));

      assertTrue(inMemoryConnector.sink("ilogg-event").received().isEmpty());
   }

   @Test
   @DisplayName("TMBF-FR-02.1: Avbruten anslutning till backend ger 500")
   void getUppgiftsbeskrivning_returns500_whenBackendConnectionReset()
   {
      // In this fk-logging version, a connection reset surfaces as a bare NPE from
      // LoggingContextClientResponseFilter with no suppressed IOException, so the framework's
      // masked-network-error detection (GlobalExceptionMapper.isNetworkError) doesn't match it
      // and it falls through to the generic 500 branch rather than 502.
      WireMockTestResource.getServer().stubFor(get(urlEqualTo("/utokadUppgiftsbeskrivning"))
            .willReturn(aResponse().withFault(com.github.tomakehurst.wiremock.http.Fault.CONNECTION_RESET_BY_PEER)));

      given()
            .when()
            .get("/api/uppgiftsbeskrivning")
            .then()
            .statusCode(500)
            .body("error", equalTo("Internal server error"));
   }

   @Test
   void readiness_reportsBackendUp()
   {
      WireMockTestResource.getServer().stubFor(head(urlMatching(".*"))
            .willReturn(aResponse().withStatus(200)));

      given()
            .when()
            .get("/q/health/ready")
            .then()
            .statusCode(200)
            .body("status", equalTo("UP"))
            .body("checks.find { it.name == 'backend' }.status", equalTo("UP"));
   }

   @Test
   void readiness_reportsBackendDown_whenBackendUnreachable()
   {
      WireMockTestResource.getServer().stubFor(head(urlMatching(".*"))
            .willReturn(aResponse().withFault(com.github.tomakehurst.wiremock.http.Fault.CONNECTION_RESET_BY_PEER)));

      given()
            .when()
            .get("/q/health/ready")
            .then()
            .statusCode(503)
            .body("status", equalTo("DOWN"))
            .body("checks.find { it.name == 'backend' }.status", equalTo("DOWN"));
   }

   static void stubTask(String body)
   {
      WireMockTestResource.getServer().stubFor(get(urlEqualTo("/" + TEST_ID))
            .willReturn(aResponse()
                  .withHeader("Content-Type", "application/json")
                  .withBody(body)));
   }
}
