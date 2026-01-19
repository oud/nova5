package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Verification;
import com.mycompany.nova5.service.dto.VerificationDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Verification} and its DTO {@link VerificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface VerificationMapper extends EntityMapper<VerificationDTO, Verification> {}
