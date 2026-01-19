package com.mycompany.nova5.service.mapper;

import static com.mycompany.nova5.domain.TitreExecutoireAsserts.*;
import static com.mycompany.nova5.domain.TitreExecutoireTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TitreExecutoireMapperTest {

    private TitreExecutoireMapper titreExecutoireMapper;

    @BeforeEach
    void setUp() {
        titreExecutoireMapper = new TitreExecutoireMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTitreExecutoireSample1();
        var actual = titreExecutoireMapper.toEntity(titreExecutoireMapper.toDto(expected));
        assertTitreExecutoireAllPropertiesEquals(expected, actual);
    }
}
