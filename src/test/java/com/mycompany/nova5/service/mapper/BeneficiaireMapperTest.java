package com.mycompany.nova5.service.mapper;

import static com.mycompany.nova5.domain.BeneficiaireAsserts.*;
import static com.mycompany.nova5.domain.BeneficiaireTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaireMapperTest {

    private BeneficiaireMapper beneficiaireMapper;

    @BeforeEach
    void setUp() {
        beneficiaireMapper = new BeneficiaireMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBeneficiaireSample1();
        var actual = beneficiaireMapper.toEntity(beneficiaireMapper.toDto(expected));
        assertBeneficiaireAllPropertiesEquals(expected, actual);
    }
}
