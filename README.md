[TOC]

# Introduction

This is a utility to help with simplifying the unit testing of OIE transformation jobs.
The utility generates a JUnit file which can then be shipped to Jira and merged to the ticket.

## Pre requisites

The following must be installed on the machine before starting to work with the OIE testing utility :  
- docker
- docker compose
- make

# General concepts

## Organization

### File naming

The tests are run on static files. For each static Hl7v2 file, there should be a corresponding
JSON file. the file names are in the format :   
`0x_request.hl7`  
`0x_response.json`

### Directory structure

The directory structure is as follows : 
```
└── client   
    └── ADT   
        ├── A01   
        │   ├── 01_request.hl7   
        │   └── 01_response.json   
        └── A03   
            ├── 01_request.hl7   
            └── 01_response.json   
    └── ORU   
        └── R30   
            ├── 01_request.hl7     
            └── 01_response.json
            
```

| level | description                 |
|-------|-----------------------------|
| 1st   | client name, without spaces |
| 2nd   | the trigger event name      |
| 3rd   | segment name                |

### Ignoring elements

In case you want to ignore an element, you replace the content with `${json-unit.ignore}`.
Example :  
```
  "meta": {
    "lastUpdated": "${json-unit.ignore}"
  },
```

# Running the tests

## Running the engine

Run `make start` in a console.
What is happening is the following. he utility comes with a `docker-compose` file which contains a clean OIE engine and preloads a couple of
useful jars into it. The pre-loaded jars are the ones in the folder `engine\custom-lib`. 
In case you need to load your own custom jars, please put them there.

## Loading a custom transformation

For the moment this part is not automated, and therefore has to be manually executed.
The steps to load a channel and deploy it via the API are as follows : 

1. Login
```
### Login
POST https://localhost:8443/api/users/_login
accept: application/json
X-Requested-With: OpenAPI
Content-Type: application/x-www-form-urlencoded

username = admin &
password = admin
```


2. Load the Channel
```
### Upload a channel
POST https://localhost:8443/api/channels
accept: application/json
X-Requested-With: OpenAPI
Content-Type: application/xml

< ./engine/transformation/fhir_processor.xml
```

3. Deploy the Channel
```
### Start Channel
POST https://localhost:8443/api/channels/_deploy
accept: application/json
X-Requested-With: OpenAPI
Content-Type: application/xml

<set>
    <string>5caf32a1-cf5f-44e5-8524-740f15a4aeac</string>
</set>
```

**Note** : The UUID provided in the body is the same UUID present in the transformation file.  
```xml
<channel version="4.5.1">
  <id>5caf32a1-cf5f-44e5-8524-740f15a4aeac</id>
...
</channel>
```

The full OIE API can be accessed [here](https://localhost:8443/api/) after starting the engine.


## Running the tests

Once the engine is started and channels are loaded. The test can be run via `make run-tests`.
It will generate a file named `report.xml` inside the `results` folder.
This file can be pushed to Jira and attached to the working ticket, or can be used to visualize the 
changes.

## Stopping the running application

In order to stop the running engine you need to run the following command in the console `make stop`.


## Fixing issues in the running tests

In case of a failing test, the application will output in diff format to the console :  
```bash
--- actual
+++ expected
@@ @@
 {
   "entry": [
+    {"resource":{"resourceType":"Observation","meta":{"extension":[{"url":"http://ibm.com/fhir/cdm/StructureDefinition/source-event-trigger","valueCodeableConcept":{"coding":[{"system":"http://terminology.hl7.org/CodeSystem/v2-0003","code":"A03"}]}},{"url":"http://ibm.com/fhir/cdm/StructureDefinition/source-record-type","valueCodeableConcept":{"coding":[{"system":"http://terminology.hl7.org/CodeSystem/v2-0076","code":"ADT"}]}},{"url":"http://ibm.com/fhir/cdm/StructureDefinition/source-record-id","valueString":"10827325"},{"url":"http://ibm.com/fhir/cdm/StructureDefinition/source-data-model-version","valueString":"2.4"},{"url":"http://ibm.com/fhir/cdm/StructureDefinition/process-client-id","valueString":"DynamicMED"}]},"identifier":[{"system":"urn:id:extID","value":"20220204073156-GeneralConsent-NAV"}],"status":"unknown","code":{"coding":[{"system":"urn:id:NAV","code":"GeneralConsent"}]},"valueString":"NICHTANGEF"}},
     {
       "resource": {
         "identifier": [
           {
             "system": "urn:id:DynamicMED",
-            "value": "239651"
+            "value": "1179286"
...
```


# Utilities

The content of hte repository is as follows :  

| directory              | contents                                                                    |
|------------------------|-----------------------------------------------------------------------------|
| engine                 | contains both the jars and a sample channel with transformations            |
| results                | the results of hte tests are stored here in junit format                    |
| source.hl7v2testing    | contains hte source code of the OIE testing utility                         |
| source.hl7v2validation | contains hte source code of the OIE validation library                      |
| tests                  | contains test examples for the transformation contained in the engine folder |


The file `mirth.http` contains examples on how to ues the OIE API.

# Documentation

All the transformations shipped **must** have an accompanying documentation. The documentation is written in markdown.
MkDocs is used to generate the documentation. The structure of hte documentation is the same as the one of the tests.

The documentation can be accessed into two ways : static and dynamic.
The static documentation is used to be uploaded to a static host, the dynamic can be used for local development.

## Static documentation

In order to generate static documentation, run `make docs-generate`. The resulting HTML files should be present 
in the `site` folder.

## Dynamic documentation

In order to generate static documentation, run `make docs-serve`. The website is accessible on http://localhost:8000/


# Hl7v2 Message validation

There are multiple ways to validate an Hl7v2 message : standard syntax, via profiles or via rulesets.
The following solution enables syntax and profile validation
In order to enable validation the file `hl7v2validation-0.0.1.jar` must be loaded in the engine.

## Syntax validation

The validation can be performed the following way :
```js
var hl7v2validation = new Packages.com.gjergjsheldija.hl7v2validation.Hl7Validation();
var result = hl7v2validation.validateMessageSyntax('ER7', msg );
```

What is happening is as follows : 
- the class `com.gjergjsheldija.hl7v2validation.Hl7Validation` is being loaded
- the validation is being performed on the incoming message with the method `hl7v2validation.validateMessageSyntax`

In case an error is found the response looks like :
```
[class ValidationResponse {
    type: ERROR
    error: Application internal error
    line_number: MSH-6(0)
    description: Validation failed: Primitive value 'aaaaaa' requires to be empty or a HL7 datetime string
}]
```

The method `validateMessageSyntax` takes two parameters as input :   
`encoding` : which can be of type `ER7` or `XML`  
`message` : the incoming Hl7v2 message
Returns `null` or a `List<ValidationResponse>`

An example unit test is present in `tests\client\MSH`.

## Profile validation

Hl7v2 messages can be validated via profiles the following way 
```js
var hl7v2validation = new Packages.com.gjergjsheldija.hl7v2validation.Hl7Validation();
var result = hl7v2validation.validateMessageAgainstProfile('ER7', msg, profile);
```

What is happening is as follows :
- the class `com.gjergjsheldija.hl7v2validation.Hl7Validation` is being loaded
- the validation is being performed on the incoming message with the method `hl7v2validation.validateMessageAgainstProfile`

In case an error is found the response looks like :
```
[class ValidationResponse {
    type: ERROR
    error: Application internal error
    line_number: 
    description: Determine encoding for message. The following is the first 50 chars of the message for reference, although this may not be where the issue is: [object Object]
```

The method `validateMessageAgainstProfile` takes three parameters as input :   
`encoding` : which can be of type `ER7` or `XML`  
`profile` : the XML of the profile   
`message` : the incoming Hl7v2 message
Returns `null` or a `List<ValidationResponse>`

An example unit test is present in `tests\client\PID`.

# Hacking

In case you want to send an HL7v2 message as a test to check the functionality of the engine, you can use the 
following example : `echo -n -e "\x0b$(cat 01_request.hl7)\x1c\x0d" | nc -q1 localhost 6661 | less`

The Makefile contains the following commands 

``` 
build              Build the container
start              Start the tests
run-tests          Run the unit tests
clean              Clean everything
pull-images        Pull all images
watch-logs         Open a tail on all the logs
push-image         Push image to the internal docker registry
stop               Stop running containers
docs-generate      Generate the docs
docs-serve         Serve the docs
```