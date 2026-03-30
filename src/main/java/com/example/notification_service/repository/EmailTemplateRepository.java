package com.example.notification_service.repository;

import com.example.notification_service.entity.EmailTemplate;
import com.example.notification_service.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * EMAIL_TEMPLATE Repository
 * 
 * Purpose: Data Access Layer for EmailTemplate entity
 * 
 * Handles queries for finding email templates by:
 * - Tenant + Notification Type (most common query)
 * - Template name
 */
@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Integer> {
    
    /**
     * Find all email templates for a specific tenant
     * 
     * SQL: SELECT * FROM email_template WHERE tenant_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @return List of all email templates for that tenant
     * 
     * Use case: Admin panel showing all templates for a company
     */
    List<EmailTemplate> findByTenantId(Integer tenantId);
    
    /**
     * Find email templates for a specific tenant and notification type
     * 
     * SQL: SELECT * FROM email_template 
     *      WHERE tenant_id = ? AND type_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param notificationType The notification type (ORDER_PLACED, etc.)
     * @return List of templates for that tenant + type combination
     * 
     * Use case: When sending ORDER_PLACED email, get the template
     * Note: A tenant might have multiple templates per type (A/B testing, versions)
     */
    List<EmailTemplate> findByTenantIdAndNotificationType(Integer tenantId, 
                                                           NotificationType notificationType);
    
    /**
     * Find a specific template by tenant + type + name
     * 
     * SQL: SELECT * FROM email_template 
     *      WHERE tenant_id = ? AND type_id = ? AND template_name = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param notificationType The notification type
     * @param templateName The specific template name
     * @return Optional containing the template if found
     * 
     * Use case: Fetch a specific version/variant of a template
     * Example: "Order Confirmation v2", "Welcome Email - Holiday Edition"
     */
    Optional<EmailTemplate> findByTenantIdAndNotificationTypeAndTemplateName(
            Integer tenantId,
            NotificationType notificationType,
            String templateName
    );
    
    /**
     * Find all templates for a notification type (across all tenants)
     * 
     * SQL: SELECT * FROM email_template WHERE type_id = ?
     * 
     * @param notificationType The notification type
     * @return List of all templates for that type
     * 
     * Use case: Analytics - See how different companies template the same notification
     */
    List<EmailTemplate> findByNotificationType(NotificationType notificationType);
    
    /**
     * Search templates by name (case-insensitive partial match)
     * 
     * SQL: SELECT * FROM email_template 
     *      WHERE tenant_id = ? AND template_name LIKE %?%
     * 
     * @param tenantId The tenant/organization ID
     * @param name Part of the template name
     * @return List of matching templates
     * 
     * Use case: Search functionality in template management UI
     */
    List<EmailTemplate> findByTenantIdAndTemplateNameContainingIgnoreCase(
            Integer tenantId, 
            String name
    );
}
