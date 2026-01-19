package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.EcheancierMoisStatutHisto;
import com.mycompany.nova5.service.dto.EcheancierMoisStatutHistoDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link EcheancierMoisStatutHisto} and its DTO {@link EcheancierMoisStatutHistoDTO}.
 */
@Mapper(componentModel = "spring")
public interface EcheancierMoisStatutHistoMapper extends EntityMapper<EcheancierMoisStatutHistoDTO, EcheancierMoisStatutHisto> {}
