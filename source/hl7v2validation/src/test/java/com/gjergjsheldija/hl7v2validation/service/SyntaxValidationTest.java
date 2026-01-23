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

import com.gjergjsheldija.hl7v2validation.model.IncomingMessage;
import com.gjergjsheldija.hl7v2validation.model.ValidationResponse;
import com.gjergjsheldija.hl7v2validation.service.SyntaxValidation;

import nl.altindag.log.LogCaptor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class SyntaxValidationTest {

    LogCaptor logCaptor = LogCaptor.forName("com.gjergjsheldija.hl7v2validation.service");

    @ParameterizedTest
    @CsvSource({
            "MSH|^~&\\\\|Unity|KSW|SynedraAIM|Synedra|aaaaaa||MDM^T02|9999|P|2.4|||NE|NE|CH|8859/1|,Validation failed: Primitive value 'aaaaaa' requires to be empty or a HL7 datetime string,'error validating syntax for ER7 message'",
            "MSH|^~&\\\\|Unity|KSW|SynedraAIM|Synedra|20210906151258||MDM^T02|9999|P|2.4|||NE|NE|CH|8859/1|,,'success validating syntax for ER7 message'",
    })
    void ER7SyntaxValidation(String input, String expected, String log) {
        logCaptor.setLogLevelToInfo();
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setMessage(input);

        SyntaxValidation syntaxValidation = new SyntaxValidation();
        List<ValidationResponse> result = syntaxValidation.ER7SyntaxValidation(incomingMessage);

        if (!Objects.isNull(result)) {
            assertThat(result.get(0).getDescription()).isEqualTo(expected);
        }
        assertThat(logCaptor.getLogs())
                .hasSize(1)
                .toString()
                .contains(log);
    }

    @ParameterizedTest
    @CsvSource({
            "<MDM_T02 xmlns=\"urn:hl7-org:v2xml\"><MSH><MSH.1>|</MSH.1><MSH.2>^~&amp;\\\\</MSH.2><MSH.3><HD.1>Unity</HD.1></MSH.3><MSH.4><HD.1>KSW</HD.1></MSH.4><MSH.5><HD.1>SynedraAIM</HD.1></MSH.5><MSH.6><HD.1>Synedra</HD.1></MSH.6><MSH.7><TS.1>20210906151258</TS.1></MSH.7><MSH.9><MSG.1>MDM</MSG.1><MSG.2>T02</MSG.2></MSH.9><MSH.10>9999</MSH.10><MSH.11><PT.1>P</PT.1></MSH.11><MSH.12><VID.1>2.4</VID.1></MSH.12><MSH.15>NE</MSH.15><MSH.16>NE</MSH.16><MSH.17>CH</MSH.17><MSH.18>8859/1</MSH.18></MSH></MDM_T02>,,'success validating syntax for XML message'",
            "<MDM_T02 xmlns=\"urn:hl7-org:v2xml\"><MSH><MSH.1>|</MSH.1><MSH.2>^~&amp;\\\\</MSH.2><MSH.3><HD.1>Unity</HD.1></MSH.3><MSH.4><HD.1>KSW</HD.1></MSH.4><MSH.5><HD.1>SynedraAIM</HD.1></MSH.5><MSH.6><HD.1>Synedra</HD.1></MSH.6><MSH.7><TS.1>aaaaaa</TS.1></MSH.7><MSH.9><MSG.1>MDM</MSG.1><MSG.2>T02</MSG.2></MSH.9><MSH.10>9999</MSH.10><MSH.11><PT.1>P</PT.1></MSH.11><MSH.12><VID.1>2.4</VID.1></MSH.12><MSH.15>NE</MSH.15><MSH.16>NE</MSH.16><MSH.17>CH</MSH.17><MSH.18>8859/1</MSH.18></MSH></MDM_T02>,Validation failed: Primitive value 'aaaaaa' requires to be empty or a HL7 datetime string,'error validating syntax for XML message'",
    })
    void XMLSyntaxValidation(String input, String expected, String log) {
        logCaptor.setLogLevelToInfo();
        IncomingMessage incomingMessage = new IncomingMessage();
        incomingMessage.setMessage(input);

        SyntaxValidation syntaxValidation = new SyntaxValidation();
        List<ValidationResponse> result = syntaxValidation.XMLSyntaxValidation(incomingMessage);

        if (!Objects.isNull(result)) {
            assertThat(result.get(0).getDescription()).isEqualTo(expected);
        }
        assertThat(logCaptor.getLogs())
                .hasSize(1)
                .toString()
                .contains(log);
    }
}