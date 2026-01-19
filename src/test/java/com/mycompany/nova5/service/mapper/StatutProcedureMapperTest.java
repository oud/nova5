package com.mycompany.nova5.service.mapper;

import static com.mycompany.nova5.domain.StatutProcedureAsserts.*;
import static com.mycompany.nova5.domain.StatutProcedureTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatutProcedureMapperTest {

    private StatutProcedureMapper statutProcedureMapper;

    @BeforeEach
    void setUp() {
        statutProcedureMapper = new StatutProcedureMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStatutProcedureSample1();
        var actual = statutProcedureMapper.toEntity(statutProcedureMapper.toDto(expected));
        assertStatutProcedureAllPropertiesEquals(expected, actual);
    }
}
