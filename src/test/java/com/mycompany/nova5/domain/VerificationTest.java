package com.mycompany.nova5.domain;

import static com.mycompany.nova5.domain.DossierTestSamples.*;
import static com.mycompany.nova5.domain.VerificationTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.nova5.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class VerificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Verification.class);
        Verification verification1 = getVerificationSample1();
        Verification verification2 = new Verification();
        assertThat(verification1).isNotEqualTo(verification2);

        verification2.setId(verification1.getId());
        assertThat(verification1).isEqualTo(verification2);

        verification2 = getVerificationSample2();
        assertThat(verification1).isNotEqualTo(verification2);
    }

    @Test
    void dossierTest() {
        Verification verification = getVerificationRandomSampleGenerator();
        Dossier dossierBack = getDossierRandomSampleGenerator();

        verification.setDossier(dossierBack);
        assertThat(verification.getDossier()).isEqualTo(dossierBack);
        assertThat(dossierBack.getVerification()).isEqualTo(verification);

        verification.dossier(null);
        assertThat(verification.getDossier()).isNull();
        assertThat(dossierBack.getVerification()).isNull();
    }
}
