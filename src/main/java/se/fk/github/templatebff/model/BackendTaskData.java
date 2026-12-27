package se.fk.github.templatebff.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

// Example of the regeltjänst's data. Replace with the GetDataResponse model from your backend's
// <namn>-openapi-jaxrs-spec artifact, as rimfrost-regel-rtf-manuell-bff does.
// Fields the BFF does not read are ignored when the response is deserialized.
public record BackendTaskData(@JsonProperty("handlaggning_id")UUID handlaggningId,BackendKund kund){}
