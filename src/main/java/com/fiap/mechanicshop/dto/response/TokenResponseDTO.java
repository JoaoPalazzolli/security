package com.fiap.mechanicshop.dto.response;

import java.time.OffsetDateTime;

/**
 * Authentication token payload returned by auth endpoints.
 *
 * <p>This record bundles the access token (JWT) and refresh token together with
 * issuance and expiration timestamps.</p>
 *
 * <p><b>Notes:</b>
 * <ul>
 *   <li>{@code accessToken} is a JWT used to authorize API requests.</li>
 *   <li>{@code refreshToken} is used to obtain a new access token without re-authentication
 *       (it may be a JWT or a persisted opaque token, depending on the implementation).</li>
 *   <li>All timestamps use {@link OffsetDateTime} to preserve timezone offset information.</li>
 * </ul>
 * </p>
 *
 * @param accessToken the access token used for authenticated requests (JWT)
 * @param refreshToken the refresh token used to obtain new tokens
 * @param tokenExpirationTime the access token expiration timestamp
 * @param refreshTokenExpirationTime the refresh token expiration timestamp
 * @param issuedAt the timestamp when the tokens were issued
 */
public record TokenResponseDTO(
        String accessToken,
        String refreshToken,
        OffsetDateTime tokenExpirationTime,
        OffsetDateTime refreshTokenExpirationTime,
        OffsetDateTime issuedAt
) {
}
