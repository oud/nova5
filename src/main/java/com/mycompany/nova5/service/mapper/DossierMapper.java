package com.mycompany.nova5.service.mapper;

import com.mycompany.nova5.domain.Dossier;
import com.mycompany.nova5.domain.Personne;
import com.mycompany.nova5.domain.Verification;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.dto.PersonneDTO;
import com.mycompany.nova5.service.dto.VerificationDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Dossier} and its DTO {@link DossierDTO}.
 */
@Mapper(componentModel = "spring")
public interface DossierMapper extends EntityMapper<DossierDTO, Dossier> {
    @Mapping(target = "verification", source = "verification", qualifiedByName = "verificationId")
    @Mapping(target = "debiteur", source = "debiteur", qualifiedByName = "personneId")
    @Mapping(target = "creancier", source = "creancier", qualifiedByName = "personneId")
    DossierDTO toDto(Dossier s);

    @Named("verificationId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    VerificationDTO toDtoVerificationId(Verification verification);

    @Named("personneId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PersonneDTO toDtoPersonneId(Personne personne);
}
