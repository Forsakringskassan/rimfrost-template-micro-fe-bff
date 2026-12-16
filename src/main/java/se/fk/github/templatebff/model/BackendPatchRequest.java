package se.fk.github.templatebff.model;

import java.util.List;

// Example of the regeltjänst's PATCH body. Replace with your backend's model.
public record BackendPatchRequest(List<BackendUpdateErsattning>ersattningar){}
