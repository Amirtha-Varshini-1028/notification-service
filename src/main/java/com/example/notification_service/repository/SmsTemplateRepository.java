package com.example.notification_service.repository;

import com.example.notification_service.entity.NotificationType;
import com.example.notification_service.entity.SmsTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * SMS_TEMPLATE Repository
 * 
 * Purpose: Data Access Layer for SmsTemplate entity
 * 
 * Similar to EmailTemplateRepository but for SMS templates
 */
@Repository
public interface SmsTemplateRepository extends JpaRepository<SmsTemplate, Integer> {
    
    /**
     * Find all SMS templates for a specific tenant
     * 
     * SQL: SELECT * FROM sms_template WHERE tenant_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @return List of all SMS templates for that tenant
     */
    List<SmsTemplate> findByTenantId(Integer tenantId);
    
    /**
     * Find SMS templates for a specific tenant and notification type
     * 
     * SQL: SELECT * FROM sms_template 
     *      WHERE tenant_id = ? AND type_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param notificationType The notification type (OTP, ORDER_UPDATE, etc.)
     * @return List of templates for that tenant + type combination
     * 
     * Use case: When sending OTP SMS, get the template
     */
    List<SmsTemplate> findByTenantIdAndNotificationType(Integer tenantId,
                                                         NotificationType notificationType);
    
    /**
     * Find a specific template by tenant + type + name
     * 
     * SQL: SELECT * FROM sms_template 
     *      WHERE tenant_id = ? AND type_id = ? AND template_name = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param notificationType The notification type
     * @param templateName The specific template name
     * @return Optional containing the template if found
     */
    Optional<SmsTemplate> findByTenantIdAndNotificationTypeAndTemplateName(
            Integer tenantId,
            NotificationType notificationType,
            String templateName
    );
    
    /**
     * Find all templates for a notification type (across all tenants)
     * 
     * SQL: SELECT * FROM sms_template WHERE type_id = ?
     * 
     * @param notificationType The notification type
     * @return List of all templates for that type
     */
    List<SmsTemplate> findByNotificationType(NotificationType notificationType);
    
    /**
     * Search templates by name (case-insensitive partial match)
     * 
     * SQL: SELECT * FROM sms_template 
     *      WHERE tenant_id = ? AND template_name LIKE %?%
     * 
     * @param tenantId The tenant/organization ID
     * @param name Part of the template name
     * @return List of matching templates
     */
    List<SmsTemplate> findByTenantIdAndTemplateNameContainingIgnoreCase(
            Integer tenantId,
            String name
    );
}
