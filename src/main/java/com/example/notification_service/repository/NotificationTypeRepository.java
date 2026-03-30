package com.example.notification_service.repository;

import com.example.notification_service.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * NOTIFICATION_TYPE Repository
 * 
 * Purpose: Data Access Layer for NotificationType entity
 * 
 * What is a Repository?
 * - Interface that extends JpaRepository
 * - Spring Data JPA automatically creates the implementation at runtime
 * - No need to write SQL queries for basic CRUD operations
 * - Spring provides: save(), findById(), findAll(), delete(), etc.
 * 
 * How to use:
 * 1. Inject this repository into your service class
 * 2. Call methods like notificationTypeRepository.findByTypeCode("ORDER_PLACED")
 * 3. Spring automatically translates to SQL and executes it
 */
@Repository
public interface NotificationTypeRepository extends JpaRepository<NotificationType, Integer> {
    
    /**
     * Find a notification type by its unique code
     * 
     * Spring automatically generates the SQL:
     * SELECT * FROM notification_type WHERE type_code = ?
     * 
     * @param typeCode The type code (e.g., "ORDER_PLACED", "OTP")
     * @return Optional containing the NotificationType if found, empty otherwise
     * 
     * Example usage:
     *   Optional<NotificationType> typeOpt = repository.findByTypeCode("OTP");
     *   if (typeOpt.isPresent()) {
     *       NotificationType type = typeOpt.get();
     *       // use the type...
     *   }
     */
    Optional<NotificationType> findByTypeCode(String typeCode);
    
    /**
     * Check if a notification type exists with the given code
     * 
     * Spring automatically generates:
     * SELECT COUNT(*) > 0 FROM notification_type WHERE type_code = ?
     * 
     * @param typeCode The type code to check
     * @return true if exists, false otherwise
     * 
     * Example usage:
     *   if (repository.existsByTypeCode("OTP")) {
     *       // Type already exists, don't create duplicate
     *   }
     */
    boolean existsByTypeCode(String typeCode);
    
    /*
     * INHERITED METHODS (provided automatically by JpaRepository):
     * 
     * - save(NotificationType entity) : Saves or updates
     * - findById(Integer id) : Find by primary key
     * - findAll() : Get all notification types
     * - deleteById(Integer id) : Delete by ID
     * - count() : Count total records
     * - existsById(Integer id) : Check if ID exists
     * 
     * And many more!
     */
}
