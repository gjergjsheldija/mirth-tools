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


package com.gjergjsheldija.hl7v2validation;

import com.gjergjsheldija.hl7v2validation.model.IncomingMessage;
import com.gjergjsheldija.hl7v2validation.model.ValidationResponse;
import com.gjergjsheldija.hl7v2validation.service.ProfileValidation;
import com.gjergjsheldija.hl7v2validation.service.SyntaxValidation;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class Hl7Validation {
    public static void main(String[] args) {
        log.info("Loading Hl7v2 validation...");
    }

     /**
     *
     * @param incomingEncoding : xml | er7
     * @param hl7v2File
     * @param hl7v2Profile
     * @return List<ValidationResponse>
     */
    public List<ValidationResponse> validateMessageAgainstProfile(String incomingEncoding, String hl7v2File, String hl7v2Profile) {
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setMessage(hl7v2File);
        incomingMessage.setProfile(hl7v2Profile);

        ProfileValidation profileValidation = new ProfileValidation(new SyntaxValidation());

        return profileValidation.validateAgainstProfile(incomingEncoding, incomingMessage);
    }

    /**
     * @param incomingEncoding : xml | er7
     * @param hl7v2File
     * @return List<ValidationResponse>
     */
    public List<ValidationResponse> validateMessageSyntax(String incomingEncoding, String hl7v2File) {
        SyntaxValidation syntaxValidation = new SyntaxValidation();
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setMessage(hl7v2File);

        return syntaxValidation.validateSyntax(incomingEncoding, incomingMessage);
    }

}


