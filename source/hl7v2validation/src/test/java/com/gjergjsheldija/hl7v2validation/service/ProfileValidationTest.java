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

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.conf.ProfileException;
import ca.uhn.hl7v2.conf.check.DefaultValidator;
import ca.uhn.hl7v2.conf.parser.ProfileParser;
import ca.uhn.hl7v2.conf.spec.RuntimeProfile;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v21.message.ACK;
import com.gjergjsheldija.hl7v2validation.model.IncomingMessage;
import com.gjergjsheldija.hl7v2validation.service.ProfileValidation;
import com.google.common.io.Resources;
import nl.altindag.log.LogCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProfileValidationTest {

    LogCaptor logCaptor = LogCaptor.forName("com.clinomic.hl7v2validation.service");

    @InjectMocks
    ProfileValidation profileValidation;

    @BeforeEach
    public void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void parseIncomingMessageXML() throws IOException {
        URL resource = Resources.getResource("ORU_R01_valid.xml");
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setMessage(Resources.toString(resource, StandardCharsets.UTF_8));

        Message result = profileValidation.parseIncomingMessage(incomingMessage);
        assertEquals("2.4", result.getVersion());
    }

    @Test
    void parseIncomingMessageHl7() throws IOException {
        URL resource = Resources.getResource("ADT_A28.hl7v2");
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setMessage(Resources.toString(resource, StandardCharsets.UTF_8));

        Message result = profileValidation.parseIncomingMessage(incomingMessage);
        assertEquals("2.4", result.getVersion());
    }

    @Test
    void parseIncomingMessageError() throws IOException {
        URL resource = Resources.getResource("ADT_A28.hl7v2");
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setMessage(" == " + Resources.toString(resource, StandardCharsets.UTF_8));

        profileValidation.parseIncomingMessage(incomingMessage);
        assertThat(logCaptor.getErrorLogs())
                .hasSize(1)
                .contains("error parsing incoming message : Determine encoding for message. The following is the first 50 chars of the message for reference, although this may not be where the issue is:  == MSH|^~\\&|Regional MPI||Master MPI|Alpha Hospit");

    }

    @Test
    void getProfileError() throws ProfileException {
        ProfileParser profileParser = Mockito.mock(ProfileParser.class);
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setProfile("test");

        doThrow(new ProfileException("test"))
                .when(profileParser).parse(any());

        profileValidation.getProfile(profileParser, incomingMessage);
        assertThat(logCaptor.getErrorLogs())
                .hasSize(1)
                .contains("error while loading profile : test");

    }

    @Test
    void getProfileValid() throws IOException {
        ProfileParser profileParser = new ProfileParser(false);
        URL resource = Resources.getResource("ADT_A01.xml");

        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setProfile(Resources.toString(resource, StandardCharsets.UTF_8));


        RuntimeProfile runtimeProfile = profileValidation.getProfile(profileParser, incomingMessage);
        assertEquals("2.3.1", runtimeProfile.getHL7Version());
    }

    @Test
    void validateMessageHL7Exception() throws HL7Exception, ProfileException {
        DefaultValidator defaultValidator = Mockito.mock(DefaultValidator.class);

        doThrow(HL7Exception.class)
                .when(defaultValidator).validate(any(), any());

        profileValidation.validateMessage(new ACK(), new RuntimeProfile(), defaultValidator);

        assertThat(logCaptor.getErrorLogs())
                .hasSize(1)
                .contains("error validating syntax for XML message : ");
    }

    @Test
    void validateMessageProfileException() throws HL7Exception, ProfileException {
        DefaultValidator defaultValidator = Mockito.mock(DefaultValidator.class);

        doThrow(ProfileException.class)
                .when(defaultValidator).validate(any(), any());

        profileValidation.validateMessage(new ACK(), new RuntimeProfile(), defaultValidator);

        assertThat(logCaptor.getErrorLogs())
                .hasSize(1)
                .contains("error loading the profile : ");
    }

    @Test
    void validateMessageValid() throws HL7Exception, ProfileException {
        DefaultValidator defaultValidator = Mockito.mock(DefaultValidator.class);
        HL7Exception[] hl7Exceptions = new HL7Exception[0];

        doReturn(hl7Exceptions)
                .when(defaultValidator).validate(any(), any());

        HL7Exception[] result = profileValidation.validateMessage(new ACK(), new RuntimeProfile(), defaultValidator);

        assertSame(hl7Exceptions, result);
        assertThat(logCaptor.getErrorLogs())
                .hasSize(0);
    }
}