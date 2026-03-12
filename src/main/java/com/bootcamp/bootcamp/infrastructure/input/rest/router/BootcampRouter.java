package com.bootcamp.bootcamp.infrastructure.input.rest.router;

import com.bootcamp.bootcamp.infrastructure.input.rest.dto.BootcampRequest;
import com.bootcamp.bootcamp.infrastructure.input.rest.dto.BootcampResponse;
import com.bootcamp.bootcamp.infrastructure.input.rest.handler.BootcampHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

@Configuration
public class BootcampRouter {

    private static final String BASE_PATH = "/api/bootcamps";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/bootcamps",
                    method = RequestMethod.POST,
                    beanClass = BootcampHandler.class,
                    beanMethod = "save",
                    operation = @Operation(
                            operationId = "createBootcamp",
                            summary = "Registrar un nuevo bootcamp",
                            requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = BootcampRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = BootcampResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Datos inválidos"),
                                    @ApiResponse(responseCode = "409", description = "El bootcamp ya existe")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/bootcamps",
                    method = RequestMethod.GET,
                    beanClass = BootcampHandler.class,
                    beanMethod = "findAll",
                    operation = @Operation(
                            operationId = "listBootcamps",
                            summary = "Listar bootcamps paginados con capacidades y tecnologías",
                            parameters = {
                                    @Parameter(name = "page", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "0")),
                                    @Parameter(name = "size", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "10")),
                                    @Parameter(name = "sortBy", in = ParameterIn.QUERY, schema = @Schema(type = "string", defaultValue = "name", allowableValues = {"name", "capabilityCount"})),
                                    @Parameter(name = "ascending", in = ParameterIn.QUERY, schema = @Schema(type = "boolean", defaultValue = "true"))
                            },
                            responses = @ApiResponse(responseCode = "200")
                    )
            ),
            @RouterOperation(
                    path = "/api/bootcamps/{id}",
                    method = RequestMethod.DELETE,
                    beanClass = BootcampHandler.class,
                    beanMethod = "deleteById",
                    operation = @Operation(
                            operationId = "deleteBootcamp",
                            summary = "Eliminar bootcamp (transaccional - HU-6)",
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true),
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Eliminado"),
                                    @ApiResponse(responseCode = "404", description = "No encontrado")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> bootcampRoutes(BootcampHandler handler) {
        return RouterFunctions
                .route(POST(BASE_PATH).and(accept(MediaType.APPLICATION_JSON)), handler::save)
                .andRoute(GET(BASE_PATH), handler::findAll)
                .andRoute(DELETE(BASE_PATH + "/{id}"), handler::deleteById);
    }
}
