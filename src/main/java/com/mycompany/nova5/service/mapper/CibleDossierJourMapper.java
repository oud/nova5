package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.CibleDossierJour;
import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.service.dto.CibleDossierJourDTO;
import com.mycompany.nova5.service.dto.DossierDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CibleDossierJour} and its DTO {@link CibleDossierJourDTO}.
 */
@Mapper(componentModel = "spring")
public interface CibleDossierJourMapper extends EntityMapper<CibleDossierJourDTO, CibleDossierJour> {
    @Mapping(target = "dossier", source = "dossier", qualifiedByName = "dossierId")
    CibleDossierJourDTO toDto(CibleDossierJour s);

    @Named("dossierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DossierDTO toDtoDossierId(Dossier dossier);
}
