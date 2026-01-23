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

import com.gjergjsheldija.hl7v2validation.Hl7Validation;
import com.gjergjsheldija.hl7v2validation.model.ValidationResponse;
import com.google.common.io.Resources;
import junit.framework.TestCase;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Hl7ValidationTest extends TestCase {

    public void testValidateMessageAgainstProfileInvalid() throws IOException {
        Hl7Validation validation = new Hl7Validation();
        URL profile = Resources.getResource("ADT_A01.xml");
        URL message = Resources.getResource("ADT_A01_invalid.hl7v2");

        ValidationResponse validationResponse = new ValidationResponse();
        validationResponse.setType("ERROR");
        validationResponse.setLine_number("-");
        validationResponse.setDescription("Message structure null doesn't match profile type of ADT_A01");
        validationResponse.setError("Application internal error");

        List<ValidationResponse> result = validation.validateMessageAgainstProfile(
                "er7",
                Resources.toString(message, StandardCharsets.UTF_8),
                Resources.toString(profile, StandardCharsets.UTF_8));
        
        assert result.size() == 67;
        assertEquals(validationResponse, result.get(0));
    }

    public void testValidateMessageAgainstProfileValid() throws IOException {
        Hl7Validation validation = new Hl7Validation();
        URL profile = Resources.getResource("ADT_A01.xml");
        URL message = Resources.getResource("ADT_A01_valid.hl7v2");

        ValidationResponse validationResponse = new ValidationResponse();
        validationResponse.setType("ERROR");
        validationResponse.setLine_number("");
        validationResponse.setDescription("The HL7 version 2.3\n" +
                "EVN is not recognized");
        validationResponse.setError("Unsupported version id");

        List<ValidationResponse> result = validation.validateMessageAgainstProfile(
                "er7",
                Resources.toString(message, StandardCharsets.UTF_8),
                Resources.toString(profile, StandardCharsets.UTF_8));

        assert result.size() == 1;
        assertEquals(validationResponse, result.get(0));
    }

    public void testValidateMessageSyntaxValidation() throws IOException {
        Hl7Validation validation = new Hl7Validation();
        URL message = Resources.getResource("ORU_R01_valid.xml");
        List<ValidationResponse> result = validation.validateMessageSyntax(
                "xml",
                Resources.toString(message, StandardCharsets.UTF_8));

        assert result == null;
    }

    public void testValidateMessageSyntaxInvalidation() throws IOException {
        Hl7Validation validation = new Hl7Validation();
        URL message = Resources.getResource("ORU_R01_invalid.xml");
        List<ValidationResponse> result = validation.validateMessageSyntax(
                "xml",
                Resources.toString(message, StandardCharsets.UTF_8));

        ValidationResponse validationResponse = new ValidationResponse();
        validationResponse.setType("ERROR");
        validationResponse.setLine_number("unknown location");
        validationResponse.setDescription("Validation failed: Primitive value 'aaaaaa' requires to be empty or a HL7 datetime string");
        validationResponse.setError("Application internal error");

        assert result.size() == 1;
        assertEquals(validationResponse, result.get(0));
    }
}