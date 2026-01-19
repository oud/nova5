package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.domain.Echeancier;
import com.mycompany.nova5.domain.EtatDetteMois;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.dto.EcheancierDTO;
import com.mycompany.nova5.service.dto.EtatDetteMoisDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link EtatDetteMois} and its DTO {@link EtatDetteMoisDTO}.
 */
@Mapper(componentModel = "spring")
public interface EtatDetteMoisMapper extends EntityMapper<EtatDetteMoisDTO, EtatDetteMois> {
    @Mapping(target = "echeancier", source = "echeancier", qualifiedByName = "echeancierId")
    @Mapping(target = "dossier", source = "dossier", qualifiedByName = "dossierId")
    EtatDetteMoisDTO toDto(EtatDetteMois s);

    @Named("echeancierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    EcheancierDTO toDtoEcheancierId(Echeancier echeancier);

    @Named("dossierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DossierDTO toDtoDossierId(Dossier dossier);
}
