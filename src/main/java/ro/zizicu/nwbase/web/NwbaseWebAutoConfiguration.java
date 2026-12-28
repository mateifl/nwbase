package ro.zizicu.nwbase.web;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/** Registers the shared error handler in every service that has nwbase on its classpath. */
@AutoConfiguration
@Import(BaseExceptionHandler.class)
public class NwbaseWebAutoConfiguration {}
