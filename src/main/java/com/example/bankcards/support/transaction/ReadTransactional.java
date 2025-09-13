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
 * Describes a transaction attributes for read-only transactions.
 *
 * <p>
 * The main goals of the annotation are:
 * <ul>
 * <li>more clearly identify read-only transactions vs write-enabled transactions</li>
 * <li>use "no rollback for any exception" policy for read-only transactions (see below)</li>
 * </ul>
 *
 * <p>
 * Policy "no rollback for any exception" solves the following problem.
 * Read-only transactional methods can be called from write-enabled transactional methods,
 * sharing the same "global" transaction. In such case, if read-only transactional method
 * throws an exception (unchecked), which may or may not be handled by caller method,
 * the whole transaction will be marked as "rollback-only".
 * And an attempt to commit by write-enabled method will fail with
 * {@link org.springframework.transaction.UnexpectedRollbackException UnexpectedRollbackException}
 * with description "Transaction silently rolled back because it has been marked as rollback-only".
 * In most cases this is not desired behavior for write-enabled method,
 * which can handle exceptions and decide if commit (proceed) or rollback (may be due to rethrowing).
 *
 * @see Transactional
 * @see WriteTransactional
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Transactional(readOnly = true, noRollbackFor = Throwable.class)
public @interface ReadTransactional {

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

}
