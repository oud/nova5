package com.mycompany.nova5.domain;

import static com.mycompany.nova5.domain.DossierTestSamples.*;
import static com.mycompany.nova5.domain.EcheancierTestSamples.*;
import static com.mycompany.nova5.domain.EtatDetteMoisTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.nova5.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EtatDetteMoisTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(EtatDetteMois.class);
        EtatDetteMois etatDetteMois1 = getEtatDetteMoisSample1();
        EtatDetteMois etatDetteMois2 = new EtatDetteMois();
        assertThat(etatDetteMois1).isNotEqualTo(etatDetteMois2);

        etatDetteMois2.setId(etatDetteMois1.getId());
        assertThat(etatDetteMois1).isEqualTo(etatDetteMois2);

        etatDetteMois2 = getEtatDetteMoisSample2();
        assertThat(etatDetteMois1).isNotEqualTo(etatDetteMois2);
    }

    @Test
    void echeancierTest() {
        EtatDetteMois etatDetteMois = getEtatDetteMoisRandomSampleGenerator();
        Echeancier echeancierBack = getEcheancierRandomSampleGenerator();

        etatDetteMois.setEcheancier(echeancierBack);
        assertThat(etatDetteMois.getEcheancier()).isEqualTo(echeancierBack);

        etatDetteMois.echeancier(null);
        assertThat(etatDetteMois.getEcheancier()).isNull();
    }

    @Test
    void dossierTest() {
        EtatDetteMois etatDetteMois = getEtatDetteMoisRandomSampleGenerator();
        Dossier dossierBack = getDossierRandomSampleGenerator();

        etatDetteMois.setDossier(dossierBack);
        assertThat(etatDetteMois.getDossier()).isEqualTo(dossierBack);

        etatDetteMois.dossier(null);
        assertThat(etatDetteMois.getDossier()).isNull();
    }
}
