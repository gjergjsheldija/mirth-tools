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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Objects;
@Data
public class ValidationResponse {

    @JsonProperty("type")
    @ApiModelProperty(required = true, value = "")
    @NotNull
    @Size(min = 1)
    private String type;

    @JsonProperty("error")
    @ApiModelProperty(required = true, value = "")
    @NotNull
    @Size(min = 1)
    private String error;

    @JsonProperty("line_number")
    @ApiModelProperty(required = true, value = "")
    @NotNull
    @Size(min = 1)
    private String line_number;

    @JsonProperty("description")
    @ApiModelProperty(required = true, value = "")
    @NotNull
    @Size(min = 1)
    private String description;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ValidationResponse validationResponse = (ValidationResponse) o;
        return Objects.equals(this.type, validationResponse.type) &&
                Objects.equals(this.error, validationResponse.error) &&
                Objects.equals(this.line_number, validationResponse.line_number) &&
                Objects.equals(this.description, validationResponse.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, error, line_number, description);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("class ValidationResponse {\n");

        sb.append("    type: ").append(toIndentedString(type)).append("\n");
        sb.append("    error: ").append(toIndentedString(error)).append("\n");
        sb.append("    line_number: ").append(toIndentedString(line_number)).append("\n");
        sb.append("    description: ").append(toIndentedString(description)).append("\n");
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
