# LabLink Pro

## Overview

**LabLink Pro** is a backend middleware built with **Java and Spring Boot**, designed to integrate **laboratory analyzers** with **LIS (Laboratory Information Systems)**.

The project focuses on **receiving, parsing, and exposing HL7 v2.x messages**, preserving the original protocol structure and making the data accessible through a REST API.

This repository was developed as a **professional portfolio project**, following clean architecture principles, strong separation of concerns, and automated testing.

---

## Version 1 (v1) Scope

The current version of LabLink Pro focuses on **receive-only HL7 processing**, providing a solid and extensible foundation for future protocol and transport implementations.

### Goals of v1

- Receive **HL7 v2.x ORU^R01** messages via HTTP
- Perform **structural parsing** of HL7 messages
- Group data according to the HL7 hierarchy:
  - **Message → PID → OBR → OBX**
- Index results by **sampleId**
  - Primary: `OBR-3` (Filler Order Number)
  - Fallback: `OBR-2` (Placer Order Number)
- Expose parsed data through a **REST API (JSON)**
- Ensure robustness through **automated tests**

> ⚠️ This version is **receive-only** and does not send ACKs or responses back to laboratory devices.

---

## Implemented Features

- ✔️ HL7 v2.x structural parsing
- ✔️ Support for multiple:
  - PID segments per message
  - OBR segments per patient
  - OBX segments per OBR
- ✔️ Filtering by `sampleId`, returning only matching OBRs
- ✔️ Support for different segment line endings (`CR`, `CRLF`, `LF`)
- ✔️ Message persistence and indexing by sample
- ✔️ Parsed HL7 messages are persisted in normalized form, preserving the original segment structure.
- ✔️ Unit tests covering realistic HL7 scenarios

---

## Out of Scope (v1)

The following features are intentionally **not implemented** in version 1:

- ❌ TCP server with MLLP
- ❌ Serial communication
- ❌ ACK message handling
- ❌ ASTM protocol support
- ❌ Mapping to LIS-specific data models
- ❌ Frontend or dashboard

These features are planned for future iterations.

---

## Architecture Overview


### Project Architecture

```text
com.lablinkpro.lablink
├── 📁 api ......................... [REST Exposure Layer]
│   ├── 📄 HL7Controller ........... Query processed HL7 messages
│   └── 📄 InboundController ....... Receive raw HL7 messages
├── 📁 application ................. [Application / Orchestration Layer]
│   ├── 📄 HL7QueryService ......... Query and retrieve processed data
│   └── 📄 IngestHl7Service ........ HL7 ingestion orchestration
├── 📁 infra.persistence ........... [Persistence Layer]
│   ├── 📁 entity .................. Database models (JPA entities)
│   │   ├── 📄 HL7MessageEntity
│   │   ├── 📄 HL7SampleIndexEntity
│   │   └── 📄 InboundMessageEntity
│   └── 📁 repository .............. Data access interfaces
│       ├── 📄 HL7MessageRepository
│       ├── 📄 HL7SampleIndexRepository
│       └── 📄 InboundMessageRepository
├── 📁 protocol .................... [Communication Protocols]
│   ├── 📁 hl7 ..................... Healthcare messaging standard
│   │   ├── 📁 model ............... HL7 protocol POJOs (MSH, PID, OBR, OBX)
│   │   └── 📁 parser .............. Parsing and grouping (PID → OBR → OBX)
│   └── 📁 llp ..................... Lower Layer Protocol (TCP)
│       ├── 📄 HL7llpDecoder ....... HL7 frame decoding
│       ├── 📄 LLP ................. LLP protocol definitions
│       └── 📄 LLPDecoder .......... Low-level protocol handler
└── 📄 LabLinkProApplication ....... Spring Boot main class

```


### Design Principles

- Clear separation of responsibilities
- HL7 protocol–oriented domain model
- Infrastructure decoupled from protocol logic
- Test-driven and maintainable codebase

---

### Main Endpoint (v1)

- `POST /api/v1/inbound`
  - Content-Type: `text/plain`
  - Receives raw HL7 v2.x messages (with or without MLLP framing)

---

## Running the Project

### Requirements

- Java **17+** (Java 21 recommended)
- Maven **3.8+**

### Run tests

```bash
./mvnw test
```

### Run the application

```bash
./mvnw spring-boot:run
```

---

## Quick Start (Demo)

### 1) Start the application

```bash
./mvnw spring-boot:run
```

#### On Windows:
```bash
.\mvnw.cmd spring-boot:run
```

### 2) Ingest an HL7 message (sample)

```bash
curl -X POST "http://localhost:8080/api/v1/inbound" \
  -H "Content-Type: text/plain" \
  --data-binary "@samples/hl7/oru_multi_obx.hl7"
```

### 3) Query latest results by sampleId

```bash
curl "http://localhost:8080/api/v1/hl7/by-sample/0001166788"
```

---

## Automated Tests

The project includes unit tests covering:

- Basic HL7 message parsing
- Correct **PID → OBR → OBX** grouping
- Multiple **OBX** segments under a single **OBR**
- Multiple **OBR** segments with the same `sampleId`
- `sampleId` fallback logic (**OBR-3 → OBR-2**)
- Robust handling of different segment separators (`CR`, `CRLF`, `LF`)

All tests use **realistic but fictitious HL7 messages**.

---

## Roadmap

Planned future improvements:

- TCP server with **MLLP** support
- Serial communication adapters
- Optional **ACK** handling
- **ASTM** protocol support
- Mapping to **LIS domain models**
- Web-based monitoring dashboard

---

## About This Project

LabLink Pro was designed to demonstrate:

- Real-world **healthcare integration** experience
- **HL7 v2.x** protocol handling
- Clean and maintainable **backend architecture**
- Robust parsing and data modeling
- Professional-level code quality suitable for **technical interviews**  
