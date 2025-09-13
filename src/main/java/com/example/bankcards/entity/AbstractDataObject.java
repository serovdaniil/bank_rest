package com.example.bankcards.entity;

import com.example.bankcards.support.jpa.type.PgUuidAsStringType;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;
import org.springframework.data.util.ProxyUtils;

import java.io.Serializable;
import java.util.Objects;

/**
 * Base abstract class for persistent data objects in the system.
 * Provides common entity properties and methods for all persistent entities.
 * Implements Serializable for proper object serialization.
 *
 * This class is inspired by Spring Data's AbstractPersistable but customized
 * for UUID-based primary keys with PostgreSQL compatibility.
 *
 * @author Serov Daniil
 * @version 1.0
 * @see org.springframework.data.jpa.domain.AbstractPersistable
 */
@MappedSuperclass
public abstract class AbstractDataObject implements Serializable {

    /**
     * Unique identifier for the entity.
     * Uses UUID as the primary key with PostgreSQL UUID type mapping.
     * The ID is generated using UUID strategy and mapped as string for compatibility.
     */
    @Id
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "UUID")
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Type(value = PgUuidAsStringType.class)
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /**
     * Compares this entity with another object for equality.
     * Two entities are considered equal if they have the same non-null ID
     * and are of the same class. Non-persisted entities (with null ID)
     * are considered different even if they are the same instance.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }

        if (!getClass().equals(ProxyUtils.getUserClass(o))) {
            return false;
        }

        AbstractDataObject that = (AbstractDataObject) o;

        if (this.getId() != null && that.getId() != null) {
            return Objects.equals(this.getId(), that.getId());
        }

        // non-persisted yet instances (id == null) should be considered as different entities
        return false;
    }

    @Override
    public int hashCode() {
        if (getId() != null) {
            return Objects.hash(getId());
        }
        else {
            return System.identityHashCode(this);
        }
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
               "id='" + id + '\'' +
               '}';
    }
}