package com.fiap.mechanicshop.dto.response;

import java.util.UUID;

/**
 * Response payload representing an access profile's permission flags.
 *
 * <p>This DTO exposes the permissions associated with a profile, indicating which
 * modules/features are enabled.</p>
 *
 * @param profileId the identifier of the profile associated with this access profile
 * @param menu whether menu-related endpoints/features are enabled
 * @param vehicle whether vehicle-related endpoints/features are enabled
 * @param user whether user-related endpoints/features are enabled
 * @param vehicle_part whether vehicle-part-related endpoints/features are enabled
 * @param order whether order-related endpoints/features are enabled
 * @param service_order whether service-order-related endpoints/features are enabled
 * @param customer whether customer-related endpoints/features are enabled
 */
public record AccessProfileResponseDTO(
        UUID profileId,
        boolean menu,
        boolean vehicle,
        boolean user,
        boolean vehicle_part,
        boolean order,
        boolean service_order,
        boolean customer
) {
}
