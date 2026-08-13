/**
 * OIE Hl7v2 Testing
 * <p>
 * Copyright (c) 2024, Gjergj sheldija
 * All rights reserved.
 *
 * @author Gjergj Sheldija <gjergj@sheldija.net>
 * @copyright 2024, Gjergj sheldija
 * @license All rights reserved.
 * @since 2024-08-20
 */

package com.gjergjsheldija.hl7v2testing;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.app.Connection;
import ca.uhn.hl7v2.app.Initiator;
import ca.uhn.hl7v2.app.TimeoutException;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.parser.Parser;
import com.deblock.jsondiff.DiffGenerator;
import com.deblock.jsondiff.diff.JsonDiff;
import com.deblock.jsondiff.matcher.*;
import com.deblock.jsondiff.viewer.PatchDiffViewer;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.http.Response;
import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.matching.EqualToJsonPattern;
import com.github.tomakehurst.wiremock.matching.MatchResult;
import com.github.tomakehurst.wiremock.matching.UrlPattern;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

@Slf4j
public class Hl7Testing {

    static WireMockServer wireMockServer;
    static Connection connection;
    static DefaultHapiContext context;
    static String testLocation;
    static String outputFile = "/results/report.xml";

    public static void main(String[] args) throws HL7Exception, IOException, ParserConfigurationException, TransformerException {

        setup();

        List<TestResult> results = testHl7Messages();
        generateJUnitReport(results, outputFile);
        log.info("DONE");

        cleanup();

    }

    private static void setup() throws HL7Exception {
        String engineHost = System.getenv().get("ENGINE_HOST");
        int engineHl7Port = Integer.parseInt(System.getenv().get("ENGINE_HL7_PORT"));
        int wiremockPort = Integer.parseInt(System.getenv().get("WIREMOCK_PORT"));
        boolean useTls = Boolean.parseBoolean(System.getenv().get("USE_TLS"));
        testLocation = System.getenv().get("TEST_LOCATION");

        log.info("Engine host : {}", engineHost);
        log.info("Engine port : {}", engineHl7Port);
        log.info("Wiremock port : {}", wiremockPort);
        log.info("TLS : {}", useTls);
        log.info("Tests location : {}", testLocation);

        context = new DefaultHapiContext();
        connection = context.newClient(engineHost, engineHl7Port, useTls);

        wireMockServer = new WireMockServer(
                options()
                        .port(wiremockPort)
        );
        wireMockServer.start();

        wireMockServer.stubFor(
                WireMock.any(UrlPattern.ANY)
                        .willReturn(WireMock
                                .aResponse()
                                .withStatus(200)
                        )
        );
    }

    @SneakyThrows
    private static void cleanup() {
        if (connection != null) {
            connection.close();
        }
        if (context != null) {
            context.close();
        }
        if (wireMockServer != null && wireMockServer.isRunning()) {
            wireMockServer.stop();
        }
    }

    @SneakyThrows
    public static List<TestResult> testHl7Messages() throws IOException {
        List<TestResult> tests = new ArrayList<>();
        File rootDir = new File(testLocation);

        Files.walk(rootDir.toPath())
                .filter(path -> path.toString().endsWith("_request.hl7"))
                .forEach(requestFile -> {
                    String responseFileName = requestFile.toString().replace("_request.hl7", "_response.json");
                    File responseFile = new File(responseFileName);

                    if (responseFile.exists()) {
                        TestResult result = sendHl7MessageAndValidateResponse(requestFile.toFile(), responseFile);
                        tests.add(new TestResult(requestFile.toFile().toString(), result.passed, result.message, result.filePath));
                    }
                    ;
                });
        return tests;
    }

    @SneakyThrows
    private static TestResult sendHl7MessageAndValidateResponse(File hl7File, File jsonResponseFile) {
        String hl7Message = new String(Files.readAllBytes(hl7File.toPath()));

        Parser parser = context.getPipeParser();
        Message message = parser.parse(hl7Message);

        String expectedJson = new String(Files.readAllBytes(jsonResponseFile.toPath()));

        TestResult testResult = new TestResult(null, true, null, null);

        log.info("Running tests for : " + hl7File.toPath());

        // Set up a listener before sending the message
        wireMockServer.addMockServiceRequestListener((Request request, Response response) -> {
            String incomingJson = request.getBodyAsString();
            MatchResult matchResult = new EqualToJsonPattern(expectedJson, true, true).match(incomingJson);

            if (!matchResult.isExactMatch()) {
                testResult.passed = false;
                CompositeJsonMatcher jsonMatcher = new CompositeJsonMatcher(
                        new LenientJsonArrayPartialMatcher(),
                        new LenientJsonObjectPartialMatcher(),
                        new LenientNumberPrimitivePartialMatcher(new StrictPrimitivePartialMatcher())
                );
                JsonDiff jsondiff = DiffGenerator.diff(incomingJson, expectedJson, jsonMatcher);
                PatchDiffViewer patch = PatchDiffViewer.from(jsondiff);
                testResult.message = patch.toString();
                log.info(patch.toString());
            }
        });

        Initiator initiator = connection.getInitiator();
        try {
            initiator.setTimeout(1000, TimeUnit.MILLISECONDS);
            initiator.sendAndReceive(message);
        } catch (TimeoutException e) {
        }

        return testResult;
    }

    private static void generateJUnitReport(List<TestResult> results, String outputFile)
            throws ParserConfigurationException, TransformerException, IOException {
        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

        Document doc = docBuilder.newDocument();
        Element rootElement = doc.createElement("testsuite");
        rootElement.setAttribute("name", "OIE Transformation Tests");
        rootElement.setAttribute("tests", String.valueOf(results.size()));
        doc.appendChild(rootElement);

        for (TestResult result : results) {
            Element testCase = doc.createElement("testcase");
            testCase.setAttribute("name", result.getFilePath());

            if (!result.isPassed()) {
                Element failure = doc.createElement("failure");
                failure.setAttribute("message", result.getMessage());
                failure.setAttribute("file", result.getFilePath());
                testCase.appendChild(failure);
            }

            rootElement.appendChild(testCase);
        }

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(outputFile));
        transformer.transform(source, result);
    }

    @Data
    @AllArgsConstructor
    private static class TestResult {
        private String filePath;
        private boolean passed;
        private String message;
        private String file;
    }

}
