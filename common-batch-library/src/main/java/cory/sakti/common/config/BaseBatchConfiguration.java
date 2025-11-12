package cory.sakti.common.config;

import cory.sakti.common.batch.listener.AuditingJobListener;
import cory.sakti.common.batch.listener.AuditingStepListener;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public abstract class BaseBatchConfiguration {
    @Autowired
    protected JobRepository jobRepository;

    @Autowired
    protected AuditingJobListener auditingJobListener;

    @Autowired
    protected AuditingStepListener auditingStepListener;

    /**
     * Creates a JobBuilder with the common auditing listener and a run ID incrementer already applied.
     *
     * @param name The name of the job.
     * @return A pre-configured JobBuilder.
     */
    protected JobBuilder jobBuilder(String name) {
        return new JobBuilder(name, jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(auditingJobListener);
    }

    /**
     * Creates a StepBuilder with the common auditing listener already applied.
     *
     * @param name The name of the step.
     * @return A pre-configured StepBuilder.
     */
    protected StepBuilder stepBuilder(String name) {
        return new StepBuilder(name, jobRepository)
                .listener(auditingStepListener);
    }
}
