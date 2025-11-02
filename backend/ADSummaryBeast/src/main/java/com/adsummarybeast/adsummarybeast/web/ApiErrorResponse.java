package com.adsummarybeast.adsummarybeast.web;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

/**
 * Standardized error payload for REST responses.
 */
@Schema(name = "ApiError", description = "Standard error payload returned by the AI conversation APIs.")
public final class ApiErrorResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "Timestamp when the error payload was generated.")
    private final OffsetDateTime timestamp;
    @Schema(description = "HTTP status code.")
    private final int status;
    @Schema(description = "Short description of the HTTP status.")
    private final String error;
    @Schema(description = "Detailed error message.")
    private final String message;
    @Schema(description = "Request path that triggered the error.")
    private final String path;

    private ApiErrorResponse(Builder builder) {
        this.timestamp = builder.timestamp != null ? builder.timestamp : OffsetDateTime.now();
        this.status = builder.status;
        this.error = builder.error;
        this.message = builder.message;
        this.path = builder.path;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private OffsetDateTime timestamp;
        private int status;
        private String error;
        private String message;
        private String path;

        private Builder() {
        }

        public Builder timestamp(OffsetDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder status(int status) {
            this.status = status;
            return this;
        }

        public Builder error(String error) {
            this.error = error;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder path(String path) {
            this.path = path;
            return this;
        }

        public ApiErrorResponse build() {
            return new ApiErrorResponse(this);
        }
    }
}
