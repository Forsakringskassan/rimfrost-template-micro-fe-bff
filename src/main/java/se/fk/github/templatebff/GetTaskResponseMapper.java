package se.fk.github.templatebff;

import se.fk.github.templatebff.model.BackendKund;
import se.fk.github.templatebff.model.BackendTaskData;
import se.fk.rimfrost.template.micro.fe.bff.jaxrsspec.controllers.generatedsource.model.GetTaskResponse;
import se.fk.rimfrost.template.micro.fe.bff.jaxrsspec.controllers.generatedsource.model.Kund;

import java.util.UUID;

// Maps the regeltjänst's data to the generated BFF response. Only what is mapped here reaches the frontend.
final class GetTaskResponseMapper
{
   private GetTaskResponseMapper()
   {
   }

   static GetTaskResponse toGetTaskResponse(UUID handlaggningId, BackendTaskData data)
   {
      return new GetTaskResponse()
            .handlaggningId(handlaggningId)
            .kund(toKund(data.kund()));
   }

   private static Kund toKund(BackendKund kund)
   {
      if (kund == null)
      {
         // kund is required in the BFF spec, so a missing kund is sent as an empty object
         return new Kund();
      }
      return new Kund()
            .fornamn(kund.fornamn())
            .efternamn(kund.efternamn());
   }
}
