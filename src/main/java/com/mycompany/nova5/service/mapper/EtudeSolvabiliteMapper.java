package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.domain.EtudeSolvabilite;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.dto.EtudeSolvabiliteDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link EtudeSolvabilite} and its DTO {@link EtudeSolvabiliteDTO}.
 */
@Mapper(componentModel = "spring")
public interface EtudeSolvabiliteMapper extends EntityMapper<EtudeSolvabiliteDTO, EtudeSolvabilite> {
    @Mapping(target = "dossier", source = "dossier", qualifiedByName = "dossierId")
    EtudeSolvabiliteDTO toDto(EtudeSolvabilite s);

    @Named("dossierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DossierDTO toDtoDossierId(Dossier dossier);
}
