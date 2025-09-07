package br.com.drivio.infrastructure.config

import com.auth0.jwk.JwkProviderBuilder
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.http.toURI
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.response.respond
import java.util.concurrent.TimeUnit

object JWTConfig {
    private const val REALM = "drivio"

    fun configureJWT(application: Application) {
        application.install(Authentication) {
            jwt("auth-jwt") {
                val jwtIssuer =
                    application.environment.config
                        .property("jwt.issuer")
                        .getString()
                val issuer = "$jwtIssuer/realms/$REALM"

                // Log issuer values for troubleshooting
                application.environment.log.info("[Auth] Configured JWT issuer base='{}' realm='{}' full='{}'", jwtIssuer, REALM, issuer)

                val jwkEndpointUrl = URLBuilder("$issuer/protocol/openid-connect/certs").build().toURI().toURL()

                val jwkProvider =
                    JwkProviderBuilder(jwkEndpointUrl)
                        .cached(10, 24, TimeUnit.HOURS)
                        .rateLimited(10, 1, TimeUnit.MINUTES)
                        .build()

                realm = REALM

                verifier(jwkProvider) {
                }

                validate { credential ->
                    if (credential.payload.getClaim("username").asString() != "") {
                        JWTPrincipal(credential.payload)
                    } else {
                        null
                    }
                }

                challenge { defaultScheme, realm ->
                    call.respond(HttpStatusCode.Unauthorized, "Token is not valid or has expired")
                }
            }
        }
    }
}
