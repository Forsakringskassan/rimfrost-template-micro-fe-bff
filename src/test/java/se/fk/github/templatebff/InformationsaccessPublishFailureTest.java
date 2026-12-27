package se.fk.github.templatebff;

import io.quarkus.test.InjectMock;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import se.fk.rimfrost.framework.bff.ilogg.ILogg;
import se.fk.rimfrost.framework.bff.ilogg.exception.ILoggException;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;
import static se.fk.github.templatebff.TemplateBFFControllerTest.TASK_BODY;
import static se.fk.github.templatebff.TemplateBFFControllerTest.TEST_ID;
import static se.fk.github.templatebff.TemplateBFFControllerTest.stubTask;

@QuarkusTest
@QuarkusTestResource(WireMockTestResource.class)
class InformationsaccessPublishFailureTest
{
   @InjectMock
   ILogg iLogg;

   @BeforeEach
   void setUp()
   {
      WireMockTestResource.getServer().resetAll();
   }

   @Test
   @DisplayName("TMBF-FR-03.3: Om eventet inte kan publiceras returneras ett fel utan ärendedata")
   void getTask_returnsErrorWithoutData_whenEventCannotBePublished() throws ILoggException
   {
      stubTask(TASK_BODY);
      Mockito.doThrow(new ILoggException("Kafka unavailable", new RuntimeException("nack")))
            .when(iLogg).publish(Mockito.any());

      given()
            .header("Authorization", "Bearer test-token")
            .when()
            .get("/api/task/" + TEST_ID)
            .then()
            .statusCode(500)
            .body("error", equalTo("Internal server error"))
            .body("kund", nullValue());
   }
}
