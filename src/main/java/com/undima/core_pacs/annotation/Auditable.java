package com.undima.core_pacs.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    /**
     * Identificador da ação executada (ex: "CREATE_USER", "LIST_PATIENTS")
     */
    String action() default "";
}
