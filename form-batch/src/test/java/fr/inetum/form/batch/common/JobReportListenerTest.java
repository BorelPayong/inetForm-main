package fr.inetum.form.batch.common;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.StepExecution;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

class JobReportListenerTest {

    private static final LocalDateTime DEBUT = LocalDateTime.of(2026, 10, 22, 8, 0);

    private final JobReportListener listener = new JobReportListener();

    private static JobExecution execution() {
        return new JobExecution(1L, new JobInstance(1L, "exemple-job"), new JobParameters());
    }

    @Test
    void duree_nulle_tant_que_le_job_n_est_pas_termine() {
        final JobExecution execution = execution();
        assertThat(JobReportListener.duree(execution)).isEqualTo(Duration.ZERO);

        execution.setStartTime(DEBUT);
        assertThat(JobReportListener.duree(execution)).isEqualTo(Duration.ZERO);
    }

    @Test
    void duree_entre_debut_et_fin() {
        final JobExecution execution = execution();
        execution.setStartTime(DEBUT);
        execution.setEndTime(DEBUT.plusSeconds(42));

        assertThat(JobReportListener.duree(execution)).isEqualTo(Duration.ofSeconds(42));
    }

    @Test
    void compte_rendu_d_un_job_termine_avec_ses_steps() {
        final JobExecution execution = execution();
        execution.setStatus(BatchStatus.COMPLETED);
        execution.setExitStatus(ExitStatus.COMPLETED);
        final StepExecution step = new StepExecution(1L, "exempleStep", execution);
        step.setReadCount(5);
        step.setWriteCount(5);
        execution.addStepExecution(step);

        assertThatNoException().isThrownBy(() -> {
            listener.beforeJob(execution);
            listener.afterJob(execution);
        });
    }

    @Test
    void compte_rendu_d_un_job_en_echec() {
        final JobExecution execution = execution();
        execution.setStatus(BatchStatus.FAILED);
        execution.setExitStatus(ExitStatus.FAILED);
        execution.addFailureException(new IllegalStateException("erreur simulee"));

        assertThatNoException().isThrownBy(() -> listener.afterJob(execution));
    }
}
