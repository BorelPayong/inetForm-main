package fr.inetum.form.batch;

import fr.inetum.form.FormBatchApplication;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = FormBatchApplication.class)
@ProfilsTest
class FormBatchApplicationIT {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private DataSource dataSource;

    @Test
    void le_contexte_batch_demarre_sur_la_datasource_technique() throws Exception {
        assertThat(jobRepository).isNotNull();
        try (var connexion = dataSource.getConnection()) {
            assertThat(connexion.getMetaData().getURL()).startsWith("jdbc:h2:mem:batch");
        }
    }
}
