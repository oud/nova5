package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.domain.Procedure;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.dto.ProcedureDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Procedure} and its DTO {@link ProcedureDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProcedureMapper extends EntityMapper<ProcedureDTO, Procedure> {
    @Mapping(target = "dossier", source = "dossier", qualifiedByName = "dossierId")
    ProcedureDTO toDto(Procedure s);

    @Named("dossierId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DossierDTO toDtoDossierId(Dossier dossier);
}
