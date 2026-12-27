package se.fk.github.templatebff.model;

import java.util.UUID;

public record BackendInformationsaccess(UUID uppgiftId,UUID regelId,String regelVersion,BackendAnvandare anvandare){}
