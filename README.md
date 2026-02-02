
# final-project-group-bf

## Project Name

### **AuraWell – Mental Health Companion for Community Health Workers**

---

## Project Overview

AuraWell is a mobile application designed to empower **Community Health Workers (CHWs)** as the frontline advocates for mental well-being. The app serves a dual purpose: it enables CHWs to **screen and identify common mental health concerns** in their communities and provides a **personal resilience toolkit** to help them manage stress and prevent burnout.

Through structured, evidence-based questionnaires and immediate, practical guidance—such as coping strategies, conversation tips, and referral resources—AuraWell helps normalize mental health discussions and strengthens community support systems. Its ultimate goal is to create **healthier caregivers and more resilient communities**.

---

## Problem Statement

Community Health Workers operate on the front lines of public health, often exposed to emotional strain and trauma. While they are well-trained to address physical health issues, they lack the **tools, training, and support** to identify and manage mental health challenges—both in their communities and within themselves.

This gap leads to two critical problems: **burnout among CHWs** and **missed opportunities for early mental health intervention**. Without accessible, integrated, and de-stigmatizing tools, CHWs struggle to provide holistic care.

AuraWell addresses this by offering a **first-of-its-kind digital support system** that safeguards the mental well-being of CHWs while enhancing their capacity to recognize and respond to mental health needs in their communities.

---

## Main Components

1. Frontend (Client Layer)

   - Mobile app used by Community Health Workers (CHWs).
   - Allows CHWs to:
     - Conduct mental health screenings (for themselves or community members).
     - View results, tips, and referrals.
   - Works offline and syncs data when connected.

2. Backend (Application Layer)

   - Handles all logic, data processing, and communication.
   - Provides secure REST APIs for the mobile app.
   - Converts data into FHIR format before storing or sending to external systems.

3. FHIR Server (Integration Layer)

   - Stores standardized health data (e.g., screenings, observations, referrals).
   - Ensures interoperability with national health systems like DHIS2 or OpenMRS.
   - Uses FHIR resources such as:
     - Patient – community member or CHW
     - Practitioner – CHW or mental health professional
     - QuestionnaireResponse – screening results
     - Observation – recorded symptoms or stress levels
     - CarePlan – referral or follow-up plan

---

## System Objectives

The overall goal of the Mental Health Screening & Support System is to help community health workers (CHWs) and individuals detect early signs of mental health challenges, provide basic support, and connect users with appropriate care services using a simple and interoperable digital platform.

1. Early Detection & Screening
2. FHIR-Compliant Data Management
3. Personalized Support & Referrals
4. Educational Resource Access
5. Offline Functionality & Sync
6. Analytics & Reporting

---


## System Workflow

Below is the data flow from user interaction to backend processing:

```
CHW Mobile App → FHIR Integration Layer API → Backend Scoring & Validation → FHIR Server → DHIS2/OpenMRS

```

## Expected Outcomes

The implementation of the Mental Health Screening and Support System (AuraWell) is expected to produce the following outcomes:

1. Improved Early Detection of Mental Health Issues
2. Enhanced Data Collection and Reporting
3. Secure and Confidential Data Management
4. Increased Mental Health Awareness
5. Evidence-Based Decision Making

### Contributors

```
Lead Developer: 26026

Team Members:
- 26035
- 25918
- 26608
- 26644
- 26680
- 25431
- 26043
- 26330
```
