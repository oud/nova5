package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Procedure;
import com.mycompany.nova5.domain.StatutProcedure;
import com.mycompany.nova5.service.dto.ProcedureDTO;
import com.mycompany.nova5.service.dto.StatutProcedureDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link StatutProcedure} and its DTO {@link StatutProcedureDTO}.
 */
@Mapper(componentModel = "spring")
public interface StatutProcedureMapper extends EntityMapper<StatutProcedureDTO, StatutProcedure> {
    @Mapping(target = "procedure", source = "procedure", qualifiedByName = "procedureId")
    StatutProcedureDTO toDto(StatutProcedure s);

    @Named("procedureId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcedureDTO toDtoProcedureId(Procedure procedure);
}
