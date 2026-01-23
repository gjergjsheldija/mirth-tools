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
import ca.uhn.hl7v2.conf.ProfileException;
import ca.uhn.hl7v2.conf.check.DefaultValidator;
import ca.uhn.hl7v2.conf.parser.ProfileParser;
import ca.uhn.hl7v2.conf.spec.RuntimeProfile;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.parser.PipeParser;
import com.gjergjsheldija.hl7v2validation.model.IncomingMessage;
import com.gjergjsheldija.hl7v2validation.model.ValidationResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedList;
import java.util.List;

@Slf4j
public class ProfileValidation {

    private SyntaxValidation syntaxValidation;
    private HapiContext context = new DefaultHapiContext();

    public ProfileValidation(SyntaxValidation syntaxValidation) {
        this.syntaxValidation = syntaxValidation;
        // we want to use the provided profile
        context.getParserConfiguration().setValidating(false);
    }

    /**
     * Validated the incoming messages against the Profile
     *
     * @return List<ValidationResponse>
     */
    public List<ValidationResponse> validateAgainstProfile(String incomingEncoding, IncomingMessage incomingMessage) {
        List<ValidationResponse> validationResult = syntaxValidation.validateSyntax(incomingEncoding, incomingMessage);
        if (validationResult != null) {
            return validationResult;
        }

        Message message = parseIncomingMessage(incomingMessage);

        ProfileParser profileParser = new ProfileParser(false);
        RuntimeProfile conformanceProfile = getProfile(profileParser, incomingMessage);

        HL7Exception[] errors =  validateMessage(message, conformanceProfile, new DefaultValidator());

        return this.MapSyntaxToValidationResponse(errors);
    }

    /**
     * Validates an incoming HL7v2 message
     *
     * @param message
     * @param conformanceProfile
     * @return
     */
    public HL7Exception[] validateMessage(Message message, RuntimeProfile conformanceProfile, DefaultValidator validator) {
        try {
            return validator.validate(message, conformanceProfile.getMessage());
        } catch (HL7Exception e) {
            log.error("error validating syntax for XML message : ", e.getMessage());
        } catch (ProfileException e) {
            log.error("error loading the profile : ", e.getMessage());
        }

        return null;
    }

    /**
     * Gets the profile and parses it to check if it's correct
     *
     * @param profileParser
     * @return
     */
    public RuntimeProfile getProfile(ProfileParser profileParser, IncomingMessage incomingMessage) {
        try {
            return profileParser.parse(incomingMessage.getProfile());
        } catch (ProfileException e) {
            log.error("error while loading profile : " + incomingMessage.getProfile(), e.getMessage());
        }

        return null;
    }

    /**
     * Parses the incoming message depending on the type
     *
     * @return Message
     */
    public Message parseIncomingMessage(IncomingMessage incomingMessage) {
        Message xmlMessage = null;
        try {
            xmlMessage = incomingMessage.getMessage().startsWith("<?xml") == true
                    ? context.getXMLParser().parse(incomingMessage.getMessage())
                    : (new PipeParser()).parse(incomingMessage.getMessage());
        } catch (HL7Exception e) {
            log.error("error parsing incoming message : " + e.getMessage());
        }
        return xmlMessage;
    }

    /**
     * Maps the returned error message to ValidationResponse
     *
     * @param validationErrors
     * @return List<ValidationResponse>
     */
    public List<ValidationResponse> MapSyntaxToValidationResponse(HL7Exception[] validationErrors) {
        List<ValidationResponse> validationResponse = new LinkedList<>();

        for (HL7Exception ve1 : validationErrors) {
            ValidationResponse vr = new ValidationResponse();
            vr.setType(ve1.getSeverity().toString());
            vr.setError(ve1.getError().getMessage());
            vr.setLine_number((ve1.getLocation() == null) ? "-" : ve1.getLocation().toString());
            vr.setDescription(ve1.getMessage());

            validationResponse.add(vr);
        }

        return validationResponse;
    }
}
