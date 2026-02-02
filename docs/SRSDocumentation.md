<<<<<<< HEAD
# Software Requirements Specification (SRS) – Part 1
## AuraWell – Mental Health Companion for Community Health Workers

## 1. Introduction

### 1.1 Purpose
The purpose of the AuraWell system is to provide Community Health Workers (CHWs) with a mobile tool that helps identify early signs of mental health challenges such as stress, anxiety, and depression among community members and CHWs themselves.

The system supports screening, guidance, mental health education, and referral generation while ensuring secure and interoperable data sharing through FHIR standards.

This SRS defines the system's objectives, required features, and interactions to guide both development and stakeholders.

### 1.2 Scope
AuraWell is a mobile-based mental health screening and support application. The system will:
- Allow CHWs to conduct mental health assessments.
- Provide immediate feedback, coping tips, and suggested actions.
- Generate referrals or follow-up plans through FHIR resources (ServiceRequest, CarePlan).
- Store and exchange data with external health systems using FHIR standards.
- Support offline functionality with synchronization when the internet is available.

The system does not provide full psychiatric diagnosis, emergency clinical evaluation, or real-time telemedicine features.

### 1.3 Definitions, Acronyms, and Abbreviations
- **CHW** – Community Health Worker
- **FHIR** – Fast Healthcare Interoperability Resources
- **Patient** – Community member or CHW undergoing screening
- **QuestionnaireResponse** – FHIR resource capturing screening answers
- **CarePlan** – Structured support or follow-up plan
- **ServiceRequest** – Referral request generated for mental health services
- **Condition** – Mental health status recorded after assessment (e.g., stress, anxiety)

## 2. Overall Description

### 2.1 Product Perspective
AuraWell is a standalone mobile application that integrates with an external FHIR server.

It follows a three-tier architecture:

1. **Client Layer (Mobile App)**
    - Used by CHWs to perform screenings and view results.
    - Works offline and syncs when connected.

2. **Application Layer (Backend API)**
    - Processes questionnaire scores.
    - Generates conditions, recommendations, referrals.
    - Converts data into FHIR-compliant formats.

3. **FHIR Server (Integration Layer)**
    - Stores standardized health records.
    - Ensures integration with systems like DHIS2 or OpenMRS.

### 2.2 Product Functions
At a high level, AuraWell will provide:
- User authentication for CHWs
- Digital mental health questionnaires
- Automatic scoring and interpretation
- Personalized recommendations & self-help tips
- Referral generation (ServiceRequest)
- Tracking of user or patient history
- Offline data capture and later synchronization
- Storage of screening data as FHIR resources
- Basic analytics & summaries of screening results

### 2.3 User Characteristics
- **Community Health Workers (Primary Users)**
    - Basic digital literacy
    - Responsible for conducting community screenings
    - Need clear, simple UI

- **Mental Health Supervisors (Secondary Users)**
    - Review summarized data
    - Provide follow-up or approve referrals

- **Community Members (Indirect Users)**
    - Participate in screenings
    - Receive basic guidance or referrals through CHWs

### 2.4 Constraints
- Must follow FHIR resource structures (Patient, QuestionnaireResponse, Condition, CarePlan, ServiceRequest).
- Must function offline where internet access is poor.
- Must maintain confidentiality and secure storage of mental health data.

### 2.5 Assumptions and Dependencies
- CHWs have Android smartphones.
- FHIR server is available and reachable for syncing.
- Screening questionnaires are based on validated tools (e.g., PHQ-9, stress assessment scales).

## 3. System Features
Below are the core system features required for the AuraWell MVP.

### 3.1 User Authentication
**Description:** CHWs log in to access the system.

**Functionalities:**
- Login with username and password
- Secure session handling
- Role-based access (CHW, Supervisor)

### 3.2 Mental Health Screening
**Description:** CHWs conduct screenings for themselves or community members.

**Functionalities:**
- Select patient or CHW self-screen
- Fill validated questionnaire (stored as FHIR QuestionnaireResponse)
- Automatic score calculation
- Display result level (normal, mild, moderate, severe)

### 3.3 Recommendation & Support Tips
**Description:** Provide personalized coping strategies and guidance.

**Functionalities:**
- Display tips based on score
- Provide emergency guidance for severe symptoms
- Offer educational content

### 3.4 Referral & Follow-Up Generation
**Description:** System generates a referral when needed.

**Functionalities:**
- Create a FHIR ServiceRequest for referral
- Create a CarePlan for follow-up
- Save referral details to the FHIR server
- Allow CHWs to track referral status

### 3.5 Patient and Screening Records
**Description:** CHWs view patient history and previous screenings.

**Functionalities:**
- Retrieve Patient resource
- View past QuestionnaireResponses
- Display trends (improved, declined)

### 3.6 Offline Data Capture & Sync
**Description:** App works in areas with no internet.

**Functionalities:**
- Save all activities locally
- Sync automatically when internet becomes available
- Handle conflicts and data validation

### 3.7 Reporting & Insights
**Description:** Provide summary statistics for CHWs or supervisors.

**Functionalities:**
- Number of screenings performed
- Cases requiring referral
- Common mental health indicators (anxiety, stress levels)
=======
# Software Requirements Specification (SRS)

# Mental Health Screening & Support System: AuraWell

## Document Control

| Field        | Value                                            |
| ------------ | ------------------------------------------------ |
| Title        | Software Requirements Specification for AuraWell |
| Version      | 1.0                                              |
| Date         | 18/11/2025                                       |
| Status       | Draft                                            |
| Prepared by  | Final Project Group BF                           |
| Prepared for | Project Supervisors & Course Instructors         |

**_Disclaimer:_**

#### This document is submitted as a final project requirement by Group BF. While it serves as a comprehensive guide for the development of the AuraWell application, it remains the intellectual property of the contributing team members. Unauthorized modification, distribution, or plagiarism of the contents herein is prohibited without explicit permission from the authors

---

## Table of Contents

1. [Introduction](#1-introduction)  
   1.1 [Purpose](#11-purpose)  
   1.2 [Scope](#12-scope)  
   1.3 [Definitions, Acronyms, and Abbreviations](#13-definitions-acronyms-and-abbreviations)  
   1.4 [References](#14-references)

2. [Overall Description](#2-overall-description)  
   2.1 [Product Perspective](#21-product-perspective)  
   2.2 [Product Functions](#22-product-functions)  
   2.3 [User Characteristics](#23-user-characteristics)  
   2.4 [Constraints](#24-constraints)  
   2.5 [User Documentation](#25-user-documentation)  
   2.6 [Assumptions & Dependencies](#26-assumptions--dependencies)

3. [System Features and Functional Requirements](#3-system-features-and-functional-requirements)  
   3.1 [User Management & Authentication](#31-user-management--authentication)  
   3.2 [Patient & Community Management](#32-patient--community-management)  
   3.3 [Mental Health Screening (Assessment)](#33-mental-health-screening-assessment)  
   3.4 [Clinical Decision Support (Scoring & Logic)](#34-clinical-decision-support-scoring--logic)  
   3.5 [Integration with External Systems (FHIR)](#35-integration-with-external-systems-fhir)  
   3.6 [Reporting & Analytics](#36-reporting--analytics)  
   3.7 [Content Management (Resilience Toolkit)](#37-content-management-resilience-toolkit)

4. [External Interface Requirements](#4-external-interface-requirements)  
   4.1 [User Interfaces](#41-user-interfaces)  
   4.2 [Software Interfaces](#42-software-interfaces)  
   4.3 [Hardware Interfaces](#43-hardware-interfaces)

5. [Non-Functional Requirements](#5-non-functional-requirements)  
   5.1 [Performance Requirements](#51-performance-requirements)  
   5.2 [Security Requirements](#52-security-requirements)  
   5.3 [Reliability & Availability](#53-reliability--availability)  
   5.4 [Usability](#54-usability)  
   5.5 [Maintainability & Interoperability](#55-maintainability--interoperability)

6. [System Models (Analysis Diagrams)](#6-system-models-analysis-diagrams)  
   6.1 [Use Case Diagram](#61-use-case-diagram)  
   6.2 [Class Diagram](#62-class-diagram)  
   6.3 [Data Flow Diagrams (Level 0, 1, 2)](#63-data-flow-diagrams-level-0-1-2)

7. [Appendices](#7-appendices)  
   7.1 [FHIR Resource JSON Examples](#71-fhir-resource-json-examples)  
   7.2 [Risk Classification Logic](#72-risk-classification-logic)

---

# 1. Introduction

## 1.1 Purpose

The purpose of this Software Requirements Specification (SRS) is to define the requirements for
AuraWell, a mobile application designed to assist Community Health Workers (CHWs). This
document details the functional and non-functional requirements, external interfaces, and design
constraints required to build a system that supports mental health screening and personal
resilience for frontline workers.

## 1.2 Scope

AuraWell is a mobile-based mental health screening and support application. The system will:

- Allow CHWs to conduct mental health assessments.
- Provide immediate feedback, coping tips, and suggested actions.
- Generate referrals or follow-up plans through FHIR resources (ServiceRequest,
  CarePlan).
- Store and exchange data with external health systems using FHIR standards.
- Support offline functionality with synchronization when the internet is available.
  The system does not provide full psychiatric diagnosis, emergency clinical evaluation, or
  real-time telemedicine features.

## 1.3 Definitions, Acronyms, and Abbreviations

- CHW – Community Health Worker
- FHIR – Fast Healthcare Interoperability Resources
- Patient – Community member or CHW undergoing screening
- QuestionnaireResponse – FHIR resource capturing screening answers
- CarePlan – Structured support or follow-up plan
- ServiceRequest – Referral request generated for mental health services
- Condition – Mental health status recorded after assessment (e.g., stress, anxiety)

## 1.4 References

- HL7 FHIR Release 4 Specification (http://hl7.org/fhir)
- World Health Organization (WHO) Mental Health Gap Action Programme (mhGAP).
- DHIS2 Integration Documentation
- OpenMRS FHIR Module Documentation

---

# 2. Overall Description

## 2.1 Product Perspective

AuraWell is a standalone mobile application that integrates with an external FHIR server.
It follows a three-tier architecture:

1. Client Layer (Mobile App)
   - Used by CHWs to perform screenings and view results.
   - Works offline and syncs when connected.
2. Application Layer (Backend API)
   - Processes questionnaire scores.
   - Generates conditions, recommendations, referrals.
   - Converts data into FHIR-compliant formats.
3. FHIR Server (Integration Layer)
   - Stores standardized health records.
   - Ensures integration with systems like DHIS2 or OpenMRS.

## 2.2 Product Functions

At a high level, AuraWell will provide:

- Authentication: Secure login for health workers.
- Screening: administering validated questionnaires (e.g., PHQ-9).
- Scoring: Automatic calculation of risk levels.
- Referral: Generating digital referral tickets (ServiceRequests).
- Self-Care: Providing coping strategies for the user.
- Synchronization: Two-way sync of clinical data.

## 2.3 User Characteristics

1. Community Health Workers (Primary Users)

- Basic digital literacy
- Responsible for conducting community screenings
- Need clear, simple UI

2. Mental Health Supervisors (Secondary Users)

- Review summarized data
- Provide follow-up or approve referrals

3. Community Members (Indirect Users)

- Participate in screenings
- Receive basic guidance or referrals through CHWs

## 2.4 Constraints

- Must follow FHIR resource structures (Patient, QuestionnaireResponse, Condition,
  CarePlan, ServiceRequest).
- Must function offline where internet access is poor.
- Must maintain confidentiality and secure storage of mental health data.

## 2.5 User Documentation

The system shall include an embedded "Help" section and a static "How-to-Use" guide
accessible within the app.

## 2.6 Assumptions & Dependencies

- CHWs have Android smartphones.
- FHIR server is available and reachable for syncing.
- Screening questionnaires are based on validated tools (e.g., PHQ-9, stress assessment
  scales).

---

# 3. System Features and Functional Requirements

## 3.1 User Management and Authentication

This feature covers how users access the system and how their identities are managed.

### 3.1.1. CHW Registration and Profile

- FR-01: The system shall allow Administrators to create accounts for CHWs.
- FR-02: The system shall store the CHW's profile details (Name, ID, Role) as a FHIR
  Practitioner resource.

### 3.1.2. Authentication and Authorization

- FR-03: The system shall allow CHWs to log in using a unique username and password.
- FR-04: The system shall support role-based access control (RBAC) to ensure CHWs
  cannot delete system-wide data.
- FR-05: The system shall store login sessions securely on the device (encrypted) to allow
  persistent access during a shift.

## 3.2 Patient & Community Management

This feature enables the management of community members (patients) who receive care.

### 3.2.1. Patient Registration

- FR-06: The system shall allow the CHW to register a new community member.
- FR-07: The system shall capture required fields including Name, Age, Gender, and
  Location, mapping them to a FHIR Patient resource.
  3.2.2. Patient Search and List
- FR-08: The system shall allow CHWs to view a paginated list of previously registered
  patients.
- FR-09: The system shall allow CHWs to search for a specific patient by Name or Patient
  ID.
- FR-10: The system shall display a summary history of previous screenings for the
  selected patient.

## 3.3 Mental Health Screening (Assessment)

This feature allows the digital administration of standardized mental health questionnaires.

### 3.3.1. Conducting Screenings

- FR-11: The system shall present validated mental health questionnaires (e.g., PHQ-9 for
  Depression, GAD-7 for Anxiety).
- FR-12: The UI shall present questions one at a time to reduce cognitive load on the user.

### 3.3.2. Response Recording

- FR-13: The system shall validate that all required questions are answered before
  submission.
- FR-14: The system shall store the results locally as a FHIR QuestionnaireResponse
  resource.

## 3.4 Clinical Decision Support (Scoring & Logic)

This feature processes the screening data to provide immediate value.

### 3.4.1. Automated Scoring

- FR-15: The system shall automatically calculate a total screening score immediately
  upon questionnaire completion.
- FR-16: The system shall generate a FHIR Condition resource if the score exceeds the
  clinical threshold (e.g., PHQ-9 > 10).

### 3.4.2. Recommendation Engine

- FR-17: Based on the calculated score, the system shall display a specific CarePlan:
  - Low Risk: Display self-care tips.
  - High Risk: Display a "Referral Required" alert.

### 3.4.3. Referral Generation

- FR-18: The system shall allow the CHW to generate a digital referral for high-risk
  patients.
- FR-19: The system shall store the referral as a FHIR ServiceRequest resource

## 3.5 Integration with External Systems (FHIR)

This feature ensures the app works as part of the larger health ecosystem.

### 3.5.1. Data Synchronization

- FR-20: The system shall automatically detect internet connectivity.
- FR-21: The system shall synchronize pending data (Patient, QuestionnaireResponse,
  Condition, ServiceRequest) to the central FHIR server without user intervention.

### 3.5.2. Conflict Resolution

- FR-22: In the event of a data version conflict, the system shall prioritize the most recent
  server data.

## 3.6 Reporting and Analytics

### 3.6.1. Performance Metrics

- FR-23: The system shall display a dashboard showing the CHW how many screenings
  they have performed in the current week.
- FR-24: The system shall generate simple visual charts showing the prevalence of specific
  conditions (e.g., "30% Anxiety") among the screened population.

## 3.7 Content Management (Resilience Toolkit)

### 3.7.1. Resilience Resources

- FR-25: The system shall provide a "Resilience Toolkit" library containing static text and
  images regarding stress management and burnout prevention for the CHW.

---

# 4. External Interface Requirements

## 4.1 User Interfaces

- Mobile UI: The application shall provide an Android mobile interface featuring standard
  forms, scrollable lists, and a bottom navigation menu for quick access to Home, Patients,
  and Profile.
![Dashboard](./UI%20prototype/dashboard.jpeg)

- Questionnaire UI: The screening interface must be simple, presenting one or a few
  questions at a time to avoid overwhelming the user. It shall feature large, touch-friendly
  buttons for answer selection. ![Questionnaire](./UI%20prototype/screeningQuest.jpeg)

- Results & Referrals Upon completion, the interface shall clearly display the risk level
  using color-coded indicators (Green/Yellow/Red) and provide immediate action buttons
  for referrals. ![UI Placeholder](./UI%20prototype/referral.png)

## 4.2 Software Interfaces

- FHIR Server: The system shall communicate with FHIR server API endpoints using
  RESTful architecture and JSON payloads.
- Local Storage: The system shall utilize SQLite (Room Database) for persistent local
  storage to support offline mode.

## 4.3 Hardware Interfaces

- Device: The application must run on Android smartphones (Minimum specs: 2GB RAM,
  Android 7.0+).
- Storage: The application shall support optional external SD card storage if internal
  memory is full.

---

# 5. Non-Functional Requirements

## 5.1 Performance Requirements

- Response Time: The app shall load patient lists within 3 seconds.
- Sync Speed: Data synchronization shall complete within 5 seconds on a stable network
  connection.

## 5.2 Security Requirements

- Encryption: All data must be encrypted at rest (on the phone) and in transit (via
  HTTPS).
- Token Storage: User authentication tokens must be securely stored using Android
  Keystore or encrypted preferences.
- Compliance: The system must follow standard FHIR security guidelines regarding
  patient data

## 5.3 Reliability & Availability

- Fault Tolerance: The app must recover automatically from network interruptions
  without crashing.
- Data Integrity: The app must not lose any entered data (such as a partially filled form)
  after a crash or battery failure.

## 5.4 Usability

- Simplicity: The interface must be simple and friendly for CHWs with basic digital
  literacy.
- Readability: Forms must be easy to navigate using large buttons, clear fonts, and
  readable text sizes.

## 5.5 Maintainability & Interoperability

- Architecture: The code shall follow Java/Android clean architecture principles (MVVM)
  to ensure ease of updates.
- Standards: The system must comply with HL7 FHIR R4 REST API definitions.
- Data Format: The system must strictly use the JSON representation of FHIR resources.

---

# 6. System Models (Analysis Diagrams)

This section provides visual representations of the system's architecture, user interactions, and
data flow.

## 6.1 Use Case Diagram

**_Figure 1 illustrates the primary interactions between the Community Health Worker (CHW) and
the System._**

![Use Case Diagram](usecase.png)

## 6.2 Class Diagram

**_Figure 2 illustrates the data objects and their relationships, mapped to FHIR standards._**

![Class Diagram](classdiagram.png)

## 6.3 Data Flow Diagrams

### Level 0:

**_Figure 3 This visualizes the entire system as a single circle._**
![DFD Level 0](DFD-Level0.png)

### Level 1:

**_Figure 4 This breaks the system into its 4 main sub-processes._**
![DFD Level 1](DFD-Level1.png)

### Level 2:

**_Figure 5 This zooms in on Process 2.0._**
![DFD Level 2](DFD-Level2.jpeg)

# 7. Appendices

## 7.1 FHIR Resource JSON Examples

The following JSON snippets demonstrate the data structure used for interoperability.

### Patient Example

```json
{
  "resourceType": "Patient",
  "id": "example-patient-01",
  "active": true,
  "name": [{ "family": "Doe", "given": ["Jane"] }],
  "gender": "female",
  "birthDate": "1985-03-15",
  "address": [{ "city": "Kigali", "country": "Rwanda" }]
}
```

### QuestionnaireResponse Example

```json
{
  "resourceType": "QuestionnaireResponse",
  "status": "completed",
  "subject": { "reference": "Patient/example-patient-01" },
  "authored": "2025-11-18T10:00:00Z",
  "item": [
    {
      "linkId": "1",
      "text": "Little interest or pleasure in doing things",
      "answer": [{ "valueInteger": 2 }]
    }
  ]
}
```

## 7.2 Risk Classification Logic

| Total Score | Risk Level        | Action Required                                 |
| ----------- | ----------------- | ----------------------------------------------- |
| 0–4         | None/Minimal      | Provide general wellness tips                   |
| 5–9         | Mild              | Watchful waiting; repeat screening              |
| 10–14       | Moderate          | **_Referral recommended_** → create CarePlan    |
| 15–19       | Moderately Severe | **_Referral required_** → create ServiceRequest |
| 20–27       | Severe            | **_Immediate action_** → contact supervisor     |
>>>>>>> dev
