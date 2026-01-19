package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.domain.InfosBancairesHisto;
import com.mycompany.nova5.domain.Personne;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.dto.InfosBancairesHistoDTO;
import com.mycompany.nova5.service.dto.PersonneDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link InfosBancairesHisto} and its DTO {@link InfosBancairesHistoDTO}.
 */
@Mapper(componentModel = "spring")
public interface InfosBancairesHistoMapper extends EntityMapper<InfosBancairesHistoDTO, InfosBancairesHisto> {
    @Mapping(target = "dossier", source = "dossier", qualifiedByName = "dossierId")
    @Mapping(target = "personne", source = "personne", qualifiedByName = "personneId")
    InfosBancairesHistoDTO toDto(InfosBancairesHisto s);

    @Named("dossierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DossierDTO toDtoDossierId(Dossier dossier);

    @Named("personneId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PersonneDTO toDtoPersonneId(Personne personne);
}
