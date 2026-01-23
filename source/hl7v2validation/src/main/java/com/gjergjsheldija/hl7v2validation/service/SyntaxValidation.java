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


package com.gjergjsheldija.hl7v2validation.service;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.parser.PipeParser;
import ca.uhn.hl7v2.parser.XMLParser;
import ca.uhn.hl7v2.validation.ValidationException;
import ca.uhn.hl7v2.validation.impl.ValidationContextFactory;
import com.gjergjsheldija.hl7v2validation.model.IncomingMessage;
import com.gjergjsheldija.hl7v2validation.model.ValidationResponse;
import com.gjergjsheldija.hl7v2validation.type.Encoding;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

@Slf4j
public class SyntaxValidation {

    private static HapiContext context = new DefaultHapiContext();
    private List<ValidationResponse> validationResponse;

    /**
     * Factory for the syntax validation
     *
     * @return ValidationResponse
     */
    public List<ValidationResponse> validateSyntax(String incomingEncoding, IncomingMessage incomingMessage) {
        Encoding encoding = Encoding.fromString(incomingEncoding);
        if (encoding == null) {
            return getInvalidEncodingResponse();
        }
        switch (Encoding.fromString(incomingEncoding)) {
            case ER7:
                return ER7SyntaxValidation(incomingMessage);
            case XML:
                return XMLSyntaxValidation(incomingMessage);
            default:
                return getInvalidEncodingResponse();
        }
    }

    private List<ValidationResponse> getInvalidEncodingResponse() {
        log.error("Invalid message encoding type.");
        ValidationResponse validationResponse = new ValidationResponse();
        validationResponse.setError("Invalid encoding.");
        return Collections.singletonList(validationResponse);
    }

    /**
     * Validates the syntax of an ER7 encoded file
     *
     * @return ValidationResponse
     */
    public List<ValidationResponse> ER7SyntaxValidation(IncomingMessage incomingMessage) {
        context.setValidationContext(ValidationContextFactory.defaultValidation());
        PipeParser parser = context.getPipeParser();


        try {
            parser.parse(incomingMessage.getMessage());
        } catch (HL7Exception e) {
            validationResponse = this.MapSyntaxToValidationResponse(e);
            log.error("error validating syntax for ER7 message : {}", e.getMessage());
            return validationResponse;
        }

        log.info("success validating syntax for ER7 message");
        return null;
    }

    /**
     * Validates the syntax of an XML encoded file
     *
     * @return ValidationResponse
     */
    public List<ValidationResponse> XMLSyntaxValidation(IncomingMessage incomingMessage) {
        context.setValidationContext(ValidationContextFactory.defaultValidation());
        XMLParser parser = context.getXMLParser();

        try {
            parser.parse(incomingMessage.getMessage());
        } catch (HL7Exception e) {
            validationResponse = this.MapSyntaxToValidationResponse(e);
            log.error("error validating syntax for XML message : {}", e.getMessage());
            return validationResponse;
        }

        log.info("success validating syntax for XML message");
        return null;
    }

    /**
     * Maps the returned error message to ValidationResponse
     *
     * @param e
     * @return ValidationResponse
     */
    private List<ValidationResponse> MapSyntaxToValidationResponse(HL7Exception e) {
        validationResponse = new LinkedList<>();

        ValidationResponse vr = new ValidationResponse();
        ValidationException ve = (ValidationException) e.getCause();
        if (ve != null) {
            vr.setType(ve.getSeverity().toString());
            vr.setError(ve.getError().getMessage());
            vr.setLine_number(e.getLocation() == null ? (ve.getLocation() == null ? "" : ve.getLocation().toString()) : e.getLocation().toString());
            vr.setDescription(ve.getMessage());
        }
        else {
            vr.setType(e.getSeverity().toString());
            vr.setError(e.getError().getMessage());
            vr.setLine_number(e.getLocation() != null ? e.getLocation().toString() : "");
            vr.setDescription(e.getMessage());
        }

        validationResponse.add(vr);

        return validationResponse;
    }
}

