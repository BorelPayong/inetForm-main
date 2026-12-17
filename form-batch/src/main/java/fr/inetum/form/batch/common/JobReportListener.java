package fr.inetum.form.batch.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.step.StepExecution;

import java.time.Duration;

/**
 * Compte rendu d'execution d'un job : statut, duree et volumetrie par step.
 * A declarer comme listener de chaque job ({@code new JobBuilder(...).listener(reportListener)}).
 */
public class JobReportListener implements JobExecutionListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(JobReportListener.class);

    @Override
    public void beforeJob(final JobExecution jobExecution) {
        LOGGER.info("Debut du job {} (execution {})", jobExecution.getJobInstance().getJobName(), jobExecution.getId());
    }

    @Override
    public void afterJob(final JobExecution jobExecution) {
        LOGGER.info("Fin du job {} : statut {}, code sortie {}, duree {}",
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getStatus(),
                jobExecution.getExitStatus().getExitCode(),
                duree(jobExecution));

        for (final StepExecution step : jobExecution.getStepExecutions()) {
            LOGGER.info("  Step {} : statut {}, lus {}, filtres {}, ecrits {}",
                    step.getStepName(), step.getStatus(), step.getReadCount(), step.getFilterCount(),
                    step.getWriteCount());
        }

        if (jobExecution.getStatus() != BatchStatus.COMPLETED) {
            jobExecution.getAllFailureExceptions()
                    .forEach(erreur -> LOGGER.error("Erreur pendant le job", erreur));
        }
    }

    static Duration duree(final JobExecution jobExecution) {
        if (jobExecution.getStartTime() == null || jobExecution.getEndTime() == null) {
            return Duration.ZERO;
        }
        return Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime());
    }
}
