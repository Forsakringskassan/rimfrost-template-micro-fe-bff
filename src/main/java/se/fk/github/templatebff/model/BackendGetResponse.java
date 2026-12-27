package se.fk.github.templatebff.model;

// The regeltjänst wraps its data together with informationsaccess data (FRMM-FR-09.1)
public record BackendGetResponse(BackendTaskData data,BackendInformationsaccess informationsaccess){}
