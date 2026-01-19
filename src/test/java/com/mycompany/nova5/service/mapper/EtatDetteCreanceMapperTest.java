package com.mycompany.nova5.service.mapper;

import static com.mycompany.nova5.domain.EtatDetteCreanceAsserts.*;
import static com.mycompany.nova5.domain.EtatDetteCreanceTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EtatDetteCreanceMapperTest {

    private EtatDetteCreanceMapper etatDetteCreanceMapper;

    @BeforeEach
    void setUp() {
        etatDetteCreanceMapper = new EtatDetteCreanceMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getEtatDetteCreanceSample1();
        var actual = etatDetteCreanceMapper.toEntity(etatDetteCreanceMapper.toDto(expected));
        assertEtatDetteCreanceAllPropertiesEquals(expected, actual);
    }
}
