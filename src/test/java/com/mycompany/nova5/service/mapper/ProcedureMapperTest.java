package com.mycompany.nova5.service.mapper;

import static com.mycompany.nova5.domain.ProcedureAsserts.*;
import static com.mycompany.nova5.domain.ProcedureTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProcedureMapperTest {

    private ProcedureMapper procedureMapper;

    @BeforeEach
    void setUp() {
        procedureMapper = new ProcedureMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getProcedureSample1();
        var actual = procedureMapper.toEntity(procedureMapper.toDto(expected));
        assertProcedureAllPropertiesEquals(expected, actual);
    }
}
