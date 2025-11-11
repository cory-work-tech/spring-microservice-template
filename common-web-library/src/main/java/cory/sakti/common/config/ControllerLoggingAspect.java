package cory.sakti.common.config;

import cory.sakti.common.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
@Slf4j
public class ControllerLoggingAspect {

    @Around("within(@org.springframework.web.bind.annotation.RestController *)")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.toShortString();
        Object[] args = joinPoint.getArgs();
        String[] paramNames = signature.getParameterNames();

        // Log method entry with parameters
        Map<String, Object> parameters = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            parameters.put(paramNames[i], args[i]);
        }
        log.info("==> Enter: {} with arguments: {}", methodName, JsonUtils.toJson(parameters));

        Object result;
        try {
            // Execute the actual controller method
            result = joinPoint.proceed();
            long elapsedTime = System.currentTimeMillis() - startTime;

            // Log method exit with result and execution time
            try {
                log.info("<== Exit: {} with result: {}. Execution time: {}ms", methodName, JsonUtils.toJson(result), elapsedTime);
            } catch (Exception e) {
                log.warn("Error logging exit result for {}: {}", methodName, e.getMessage());
            }

            return result;
        } catch (Throwable throwable) {
            long elapsedTime = System.currentTimeMillis() - startTime;
            // Log exception
            log.error("!!! Exception in {}: {}. Execution time: {}ms", methodName, throwable.getMessage(), elapsedTime, throwable);

            // Re-throw the exception to be handled by global exception handlers
            throw throwable;
        }
    }
}