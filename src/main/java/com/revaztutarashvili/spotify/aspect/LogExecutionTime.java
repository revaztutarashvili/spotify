package com.revaztutarashvili.spotify.aspect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * This annotation is used to mark methods whose execution time should be logged.
 * When a method is annotated with @LogExecutionTime, the LoggingAspect will
 * intercept its execution, measure the time taken, and log it.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogExecutionTime {
}