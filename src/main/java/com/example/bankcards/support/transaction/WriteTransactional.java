package com.example.bankcards.support.transaction;

import org.springframework.core.annotation.AliasFor;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Describes a transaction attributes for write-enabled transactions.
 *
 * <p>
 * The main goals of the annotation are:
 * <ul>
 * <li>more clearly identify read-only transactions vs write-enabled transactions</li>
 * <li>may be use some global-wide attributes values</li>
 * </ul>
 *
 * @see Transactional
 * @see ReadTransactional
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Transactional(rollbackFor = Throwable.class)
public @interface WriteTransactional {

    /**
     * @see Transactional#value()
     */
    @AliasFor(annotation = Transactional.class, attribute = "value")
    String value() default "";

    /**
     * @see Transactional#transactionManager()
     */
    @AliasFor(annotation = Transactional.class, attribute = "transactionManager")
    String transactionManager() default "";

    /**
     * @see Transactional#label()
     */
    @AliasFor(annotation = Transactional.class, attribute = "label")
    String[] label() default {};

    /**
     * @see Transactional#propagation()
     */
    @AliasFor(annotation = Transactional.class, attribute = "propagation")
    Propagation propagation() default Propagation.REQUIRED;

    /**
     * @see Transactional#isolation()
     */
    @AliasFor(annotation = Transactional.class, attribute = "isolation")
    Isolation isolation() default Isolation.DEFAULT;

    /**
     * @see Transactional#timeout()
     */
    @AliasFor(annotation = Transactional.class, attribute = "timeout")
    int timeout() default TransactionDefinition.TIMEOUT_DEFAULT;

    /**
     * @see Transactional#timeoutString()
     */
    @AliasFor(annotation = Transactional.class, attribute = "timeoutString")
    String timeoutString() default "";

    /**
     * @see Transactional#noRollbackFor()
     */
    @AliasFor(annotation = Transactional.class, attribute = "noRollbackFor")
    Class<? extends Throwable>[] noRollbackFor() default {};

}
