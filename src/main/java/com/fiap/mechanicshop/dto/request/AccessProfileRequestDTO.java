package com.fiap.mechanicshop.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for updating an access profile's permission flags.
 *
 * <p>Each boolean field represents whether a given feature/module is enabled for the
 * corresponding access profile.</p>
 *
 * @param menu enables access to menu-related endpoints/features
 * @param vehicle enables access to vehicle-related endpoints/features
 * @param user enables access to user-related endpoints/features
 * @param vehiclePart enables access to vehicle-part-related endpoints/features
 * @param order enables access to order-related endpoints/features
 * @param serviceOrder enables access to service-order-related endpoints/features
 * @param customer enables access to customer-related endpoints/features
 */
public record AccessProfileRequestDTO(

        @NotNull(message = "O campo menu é obrigatório.")
        Boolean menu,

        @NotNull(message = "O campo vehicle é obrigatório.")
        Boolean vehicle,

        @NotNull(message = "O campo user é obrigatório.")
        Boolean user,

        @NotNull(message = "O campo vehicle_part é obrigatório.")
        @JsonProperty("vehicle_part")
        Boolean vehiclePart,

        @NotNull(message = "O campo order é obrigatório.")
        Boolean order,

        @NotNull(message = "O campo service_order é obrigatório.")
        @JsonProperty("service_order")
        Boolean serviceOrder,

        @NotNull(message = "O campo customer é obrigatório.")
        Boolean customer
) {
}
