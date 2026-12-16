package se.fk.github.templatebff.integration;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import se.fk.github.templatebff.model.BackendGetResponse;
import se.fk.github.templatebff.model.BackendPatchRequest;
import se.fk.github.templatebff.model.BackendUppgiftsbeskrivning;

// Paths of a manual regeltjänst built on rimfrost-framework-regel-manuell.
// The Authorization header is forwarded by rimfrost-framework-bff, so it is not declared here.
@RegisterRestClient(configKey = "backend")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface BackendClient
{
   @GET
   @Path("/{handlaggningId}")
   BackendGetResponse getTask(@PathParam("handlaggningId") String handlaggningId);

   @PATCH
   @Path("/{handlaggningId}")
   void patchTask(
         @PathParam("handlaggningId") String handlaggningId,
         BackendPatchRequest body);

   @POST
   @Path("/{handlaggningId}/done")
   void taskDone(@PathParam("handlaggningId") String handlaggningId);

   @GET
   @Path("/utokadUppgiftsbeskrivning")
   BackendUppgiftsbeskrivning getUppgiftsbeskrivning();
}
