package cory.sakti.common.tasklet;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.Nullable;

@Configuration
@RequiredArgsConstructor
@Slf4j
public abstract class AbstractAuditedTasklet implements Tasklet {


    /**
     * The main execution method. It handles logging and calls the subclass's specific logic.
     * This method is 'final' to ensure the logging structure is always enforced.
     */
    @Override
    @Nullable
    public final RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Tasklet execution started.");
        try {
            // Delegate the actual work to the subclass.
            executeTask(contribution, chunkContext);

            log.info("Tasklet execution finished successfully.");
            return RepeatStatus.FINISHED;
        } catch (Exception e) {
            log.error("Tasklet execution failed with an exception.", e);
            // Re-throw the exception to ensure the step fails correctly.
            throw e;
        }
    }

    /**
     * Subclasses must implement this method to perform the actual task.
     * @param contribution The step contribution.
     * @param chunkContext The chunk context.
     * @throws Exception if an error occurs.
     */
    protected abstract void executeTask(StepContribution contribution, ChunkContext chunkContext) throws Exception;
}
