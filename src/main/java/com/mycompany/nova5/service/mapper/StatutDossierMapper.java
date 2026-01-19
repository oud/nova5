package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.domain.StatutDossier;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.dto.StatutDossierDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link StatutDossier} and its DTO {@link StatutDossierDTO}.
 */
@Mapper(componentModel = "spring")
public interface StatutDossierMapper extends EntityMapper<StatutDossierDTO, StatutDossier> {
    @Mapping(target = "dossier", source = "dossier", qualifiedByName = "dossierId")
    StatutDossierDTO toDto(StatutDossier s);

    @Named("dossierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DossierDTO toDtoDossierId(Dossier dossier);
}
