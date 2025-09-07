package br.com

import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class ApplicationTest {
    @Test
    fun testRoot() =
        testApplication {
            environment {
                config =
                    MapApplicationConfig().apply {
                        put("database.url", "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1")
                        put("database.user", "sa")
                        put("database.password", "")
                        put("jwt.issuer", "http://localhost:8081")
                    }
            }
            application {
                module()
            }
            client.get("/").apply {
                assertEquals(HttpStatusCode.OK, status)
            }
        }
}
