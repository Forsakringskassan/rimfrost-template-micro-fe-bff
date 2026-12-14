package se.fk.github.templatebff.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import se.fk.github.templatebff.model.BackendAnvandare;
import se.fk.github.templatebff.model.BackendInformationsaccess;
import se.fk.rimfrost.framework.bff.ilogg.ILogg;
import se.fk.rimfrost.framework.bff.ilogg.exception.ILoggException;
import se.fk.rimfrost.informationsaccess.Idtyp;
import se.fk.rimfrost.informationsaccess.InformationsaccessEvent;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Publishes an informationsaccess event via ILogg for the data the BFF sends to the frontend (TMBF-FR-03).
 */
@ApplicationScoped
public class InformationsaccessPublisher
{
   // TODO: Change to the name of your BFF
   static final String KALLA = "rimfrost-template-micro-fe-bff";

   private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>()
   {
   };

   @Inject
   ILogg iLogg;

   @Inject
   ObjectMapper objectMapper;

   /**
    * @param handlaggningId     the handläggning the data belongs to
    * @param informationsaccess the informationsaccess part of the regeltjänst's response
    * @param visadInformation   the data that is sent to the frontend
    * @throws InformationsaccessPublishException if the access cannot be logged; the data must then not be shown
    */
   public void publish(String handlaggningId, BackendInformationsaccess informationsaccess, Object visadInformation)
   {
      if (!isComplete(informationsaccess))
      {
         // TMBF-FR-03.3: without complete informationsaccess data the access cannot be logged
         throw new InformationsaccessPublishException(
               "Backend response has no complete informationsaccess for handlaggning " + handlaggningId, null);
      }

      var event = new InformationsaccessEvent();
      event.setId(UUID.randomUUID().toString());
      event.setAnvandare(toIdtyp(informationsaccess.anvandare()));
      event.setTidpunkt(OffsetDateTime.now());
      event.setKalla(KALLA);
      event.setHandlaggningId(handlaggningId);
      event.setUppgiftId(informationsaccess.uppgiftId().toString());
      event.setRegelId(informationsaccess.regelId().toString());
      event.setRegelVersion(informationsaccess.regelVersion());
      event.setVisadInformation(objectMapper.convertValue(visadInformation, MAP_TYPE));

      try
      {
         iLogg.publish(event);
      }
      catch (ILoggException e)
      {
         // TMBF-FR-03.3: no data is shown unless the access could be logged
         throw new InformationsaccessPublishException(
               "Failed to publish informationsaccess event for uppgift " + informationsaccess.uppgiftId(), e);
      }
   }

   // uppgiftId, regelId and anvandare are required in the iloggning event (rimfrost-service-iloggning-asyncapi)
   private static boolean isComplete(BackendInformationsaccess informationsaccess)
   {
      return informationsaccess != null
            && informationsaccess.uppgiftId() != null
            && informationsaccess.regelId() != null
            && informationsaccess.anvandare() != null
            && informationsaccess.anvandare().typId() != null
            && informationsaccess.anvandare().varde() != null;
   }

   private static Idtyp toIdtyp(BackendAnvandare anvandare)
   {
      var idtyp = new Idtyp();
      idtyp.setTypId(anvandare.typId());
      idtyp.setVarde(anvandare.varde());
      return idtyp;
   }
}
