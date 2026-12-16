package se.fk.github.templatebff.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BackendUpdateErsattning(@JsonProperty("ersattning_id")String ersattningId,String beslutsutfall){}
