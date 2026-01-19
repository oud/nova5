package com.mycompany.nova5.service.mapper;

import static com.mycompany.nova5.domain.StatutDossierAsserts.*;
import static com.mycompany.nova5.domain.StatutDossierTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatutDossierMapperTest {

    private StatutDossierMapper statutDossierMapper;

    @BeforeEach
    void setUp() {
        statutDossierMapper = new StatutDossierMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStatutDossierSample1();
        var actual = statutDossierMapper.toEntity(statutDossierMapper.toDto(expected));
        assertStatutDossierAllPropertiesEquals(expected, actual);
    }
}
