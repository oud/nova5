package com.mycompany.nova5.service.mapper;

import static com.mycompany.nova5.domain.SituationProAsserts.*;
import static com.mycompany.nova5.domain.SituationProTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SituationProMapperTest {

    private SituationProMapper situationProMapper;

    @BeforeEach
    void setUp() {
        situationProMapper = new SituationProMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSituationProSample1();
        var actual = situationProMapper.toEntity(situationProMapper.toDto(expected));
        assertSituationProAllPropertiesEquals(expected, actual);
    }
}
