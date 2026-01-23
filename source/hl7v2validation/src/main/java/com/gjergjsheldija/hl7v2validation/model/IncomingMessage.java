/**
 * MIRTH Hl7v2 Validation
 * <p>
 * Copyright (c) 2024, Gjergj Sheldija
 * All rights reserved.
 *
 * @author Gjergj Sheldija <gjergj@sheldija.net>
 * @copyright 2024, Gjergj Sheldija
 * @license All rights reserved.
 * @since 2024-08-22
 */


package com.gjergjsheldija.hl7v2validation.model;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.Valid;
import lombok.Data;

import javax.validation.constraints.*;

/**
 * IncomingMessage
 */
@Data
public class IncomingMessage {
    /**
     * Gets or Sets version
     */
    public enum VersionEnum {
        _2_1("2.1"),
        _2_2("2.2"),
        _2_3("2.3"),
        _2_3_1("2.3.1"),
        _2_4("2.4"),
        _2_5("2.5"),
        _2_5_1("2.5.1"),
        _2_6("2.6"),
        _2_7("2.7"),
        _2_8("2.8"),
        _2_8_1("2.8.1");

        private String value;

        VersionEnum(String value) {
            this.value = value;
        }

        @JsonValue
        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return String.valueOf(value);
        }

        @JsonCreator
        public static VersionEnum fromValue(String value) {
            for (VersionEnum b : VersionEnum.values()) {
                if (b.value.equals(value)) {
                    return b;
                }
            }
            throw new IllegalArgumentException("Unexpected value '" + value + "'");
        }
    }

    @JsonProperty("version")
    @ApiModelProperty(example = "2.5.1", value = "")
    private VersionEnum version;

    @JsonProperty("message")
    @ApiModelProperty(required = true, value = "")
    @NotNull
    @Size(min = 20)
    private String message;

    @JsonProperty("profile")
    @Valid
    @ApiModelProperty(value = "the name of the conformance profile or the schema to validate against")
    private String profile = null;

    public IncomingMessage version(VersionEnum version) {
        this.version = version;
        return this;
    }

    public IncomingMessage message(String message) {
        this.message = message;
        return this;
    }

    public IncomingMessage profile(String profile) {
        this.profile = profile;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        IncomingMessage message = (IncomingMessage) o;
        return Objects.equals(this.version, message.version) &&
                Objects.equals(this.message, message.message) &&
                Objects.equals(this.profile, message.profile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(version, message, profile);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("class IncomingMessage {\n");

        sb.append("    version: ").append(toIndentedString(version)).append("\n");
        sb.append("    message: ").append(toIndentedString(message)).append("\n");
        sb.append("    profile: ").append(toIndentedString(profile)).append("\n");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Convert the given object to string with each line indented by 4 spaces
     * (except the first line).
     */
    private String toIndentedString(Object o) {
        if (o == null) {
            return "null";
        }
        return o.toString().replace("\n", "\n    ");
    }
}

