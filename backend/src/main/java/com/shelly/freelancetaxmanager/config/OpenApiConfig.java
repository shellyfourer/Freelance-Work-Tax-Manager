package com.shelly.freelancetaxmanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;

/*
 Swagger / OpenAPI setup. Springdoc builds the spec from the controllers and DTOs
 this class adds what cannot be derived from them: the API description, the
 authentication schemes and the responses every endpoint can return
 Docs are enabled in the dev profile only
 */
@Configuration
public class OpenApiConfig {

    private static final String SESSION_SCHEME = "session";
    private static final String CSRF_SCHEME = "csrf";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Freelance Tax Manager API")
                        .version("v1")
                        .description("""
                                Backend for tracking freelance income and estimating taxes.

                                **Authentication.** Log in with Google in the same browser first \
                                (open /oauth2/authorization/google). The session cookie (JSESSIONID) \
                                is then sent automatically. Every endpoint below needs it.

                                **CSRF.** POST, PUT and DELETE also need the X-XSRF-TOKEN header. \
                                Copy the value of the XSRF-TOKEN cookie into the Authorize dialog.

                                **Errors.** Error bodies look like {"error": "message"}. \
                                Validation errors read "field: message".

                                **Ownership.** Records and clients belong to the logged-in user. \
                                Someone else's id gives 404, the same as a missing id.

                                **Not in this spec.** The real-time calculator uses the WebSocket \
                                /ws/tax-calculator, which OpenAPI cannot describe."""))
                .components(new Components()
                        .addSecuritySchemes(SESSION_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JSESSIONID")
                                .description("Set by the Google login. The browser sends it for you."))
                        .addSecuritySchemes(CSRF_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-XSRF-TOKEN")
                                .description("Value of the XSRF-TOKEN cookie. Required for POST, PUT and DELETE.")))
                .addSecurityItem(new SecurityRequirement().addList(SESSION_SCHEME).addList(CSRF_SCHEME));
    }

    /* Adds the responses that apply to every endpoint, so controllers only describe their own. */
    @Bean
    public OperationCustomizer commonResponses() {
        return (operation, handlerMethod) -> {
            var responses = operation.getResponses();
            responses.addApiResponse("401", new ApiResponse().description("Not logged in. Empty body."));
            if (!handlerMethod.hasMethodAnnotation(GetMapping.class)) {
                responses.addApiResponse("403", new ApiResponse()
                        .description("Missing or invalid CSRF token. Not in the {\"error\"} format."));
            }
            responses.addApiResponse("500", new ApiResponse()
                    .description("Unexpected error, including malformed JSON or a non-numeric id. "
                            + "Body: {\"error\": \"An unexpected error occurred\"}"));
            return operation;
        };
    }
}
