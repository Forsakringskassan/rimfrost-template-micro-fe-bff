package se.fk.github.templatebff;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.templatebff.integration.BackendClient;
import se.fk.github.templatebff.integration.InformationsaccessPublisher;
import se.fk.github.templatebff.model.BackendGetResponse;
import se.fk.github.templatebff.model.BackendPatchRequest;
import se.fk.github.templatebff.model.BackendUpdateErsattning;
import se.fk.github.templatebff.model.BackendUppgiftsbeskrivning;
import se.fk.rimfrost.framework.bff.logging.LogContext;
import se.fk.rimfrost.template.micro.fe.bff.jaxrsspec.controllers.generatedsource.TemplateBffControllerApi;
import se.fk.rimfrost.template.micro.fe.bff.jaxrsspec.controllers.generatedsource.model.GetTaskResponse;
import se.fk.rimfrost.template.micro.fe.bff.jaxrsspec.controllers.generatedsource.model.GetUppgiftsbeskrivningResponse;
import se.fk.rimfrost.template.micro.fe.bff.jaxrsspec.controllers.generatedsource.model.HealthResponse;
import se.fk.rimfrost.template.micro.fe.bff.jaxrsspec.controllers.generatedsource.model.PatchTaskRequest;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

// Paths, parameters and validation come from the generated interface (rimfrost-template-micro-fe-bff-openapi).
// The interface has no class-level @Path, so it is declared here to make this a REST resource.
// The Authorization header is forwarded to the backend by rimfrost-framework-bff.
@ApplicationScoped
@Path("")
public class TemplateBFFController implements TemplateBffControllerApi
{
   private static final Logger LOGGER = LoggerFactory.getLogger(TemplateBFFController.class);

   @RestClient
   BackendClient backendClient;

   @Inject
   InformationsaccessPublisher informationsaccessPublisher;

   @Override
   public HealthResponse getHealth()
   {
      return new HealthResponse().status("ok").timestamp(OffsetDateTime.now());
   }

   @Override
   public GetTaskResponse getTask(UUID handlaggningId)
   {
      LOGGER.debug("GET /api/task/{}", handlaggningId);
      return withLogContext(handlaggningId, () -> {
         BackendGetResponse response = backendClient.getTask(handlaggningId.toString());
         if (response == null || response.data() == null)
         {
            // An answer without data is an upstream error, not an empty task, and nothing is shown or logged
            throw new IllegalStateException("Backend response has no data for handlaggning " + handlaggningId);
         }
         // Only data is sent to the frontend; informationsaccess is published as an iloggning event.
         // Map before publishing, so that what is logged is exactly what is shown.
         GetTaskResponse task = GetTaskResponseMapper.toGetTaskResponse(handlaggningId, response.data());
         informationsaccessPublisher.publish(handlaggningId.toString(), response.informationsaccess(), task);
         return task;
      });
   }

   @Override
   public void patchTask(UUID handlaggningId, PatchTaskRequest body)
   {
      LOGGER.debug("PATCH /api/task/{}", handlaggningId);
      withLogContext(handlaggningId, () -> backendClient.patchTask(handlaggningId.toString(),
            new BackendPatchRequest(List.of(new BackendUpdateErsattning(
                  body.getErsattningId().toString(),
                  body.getBeslutsutfall().toString())))));
   }

   @Override
   public void taskDone(UUID handlaggningId)
   {
      LOGGER.debug("POST /api/task/{}/done", handlaggningId);
      withLogContext(handlaggningId, () -> backendClient.taskDone(handlaggningId.toString()));
   }

   @Override
   public GetUppgiftsbeskrivningResponse getUppgiftsbeskrivning()
   {
      LOGGER.debug("GET /api/uppgiftsbeskrivning");
      BackendUppgiftsbeskrivning response = backendClient.getUppgiftsbeskrivning();
      return new GetUppgiftsbeskrivningResponse().beskrivning(response == null ? null : response.beskrivning());
   }

   // Exceptions are left to propagate to the framework's GlobalExceptionMapper; this only
   // scopes the handlaggningId MDC key for the duration of the call.
   private <T> T withLogContext(UUID handlaggningId, Supplier<T> action)
   {
      try (LogContext ignored = LogContext.put("handlaggningId", handlaggningId.toString()))
      {
         return action.get();
      }
   }

   private void withLogContext(UUID handlaggningId, Runnable action)
   {
      withLogContext(handlaggningId, () -> {
         action.run();
         return null;
      });
   }
}
