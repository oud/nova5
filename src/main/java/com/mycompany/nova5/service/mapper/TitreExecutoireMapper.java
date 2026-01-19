package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.domain.TitreExecutoire;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.dto.TitreExecutoireDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TitreExecutoire} and its DTO {@link TitreExecutoireDTO}.
 */
@Mapper(componentModel = "spring")
public interface TitreExecutoireMapper extends EntityMapper<TitreExecutoireDTO, TitreExecutoire> {
    @Mapping(target = "dossier", source = "dossier", qualifiedByName = "dossierId")
    TitreExecutoireDTO toDto(TitreExecutoire s);

    @Named("dossierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DossierDTO toDtoDossierId(Dossier dossier);
}
