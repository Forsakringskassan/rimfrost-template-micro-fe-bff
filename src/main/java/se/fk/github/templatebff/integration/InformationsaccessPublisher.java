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
      if (informationsaccess == null)
      {
         // TMBF-FR-03.3: without informationsaccess data the access cannot be logged
         throw new InformationsaccessPublishException(
               "Backend response has no informationsaccess for handlaggning " + handlaggningId, null);
      }

      var event = new InformationsaccessEvent();
      event.setId(UUID.randomUUID().toString());
      event.setAnvandare(toIdtyp(informationsaccess.anvandare()));
      event.setTidpunkt(OffsetDateTime.now());
      event.setKalla(KALLA);
      event.setHandlaggningId(handlaggningId);
      event.setUppgiftId(String.valueOf(informationsaccess.uppgiftId()));
      event.setRegelId(String.valueOf(informationsaccess.regelId()));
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

   private static Idtyp toIdtyp(BackendAnvandare anvandare)
   {
      if (anvandare == null)
      {
         return null;
      }
      var idtyp = new Idtyp();
      idtyp.setTypId(anvandare.typId());
      idtyp.setVarde(anvandare.varde());
      return idtyp;
   }
}
