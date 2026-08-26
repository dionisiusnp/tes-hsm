package com.tes.backend.swagger;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses({
        @ApiResponse(
                responseCode = "400",
                description = "Bad Request",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "401",
                description = "Unauthorized",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "500",
                description = "Internal Server Error",
                content = @Content
        )
})
public @interface CommonApiResponses {
}