# Portal de Becas – Estado 🇪🇸

A desktop application built with Java Swing that simulates the process of applying for a Spanish state scholarship.

The project focuses on creating a clear step-by-step experience, combining form validation, progress feedback, eligibility logic and XML export in a simple institutional interface.

> Educational project — not affiliated with the Spanish Government or the official Cl@ve service.

---

## Preview

<p align="center">
  <img src="docs/preview-home.png" alt="Portal de Becas preview" width="850">
</p>

---

## About

Portal de Becas – Estado was created as part of my Interface Development studies.

The application guides the user through a complete scholarship application process, from a simulated Cl@ve PIN login to the final review and XML export.

Instead of using one long form, the process is divided into smaller steps to make the application easier to follow.

### Application flow

`Home` → `Cl@ve PIN` → `Personal Data` → `Academic Data` → `Financial Data` → `Eligibility` → `Review` → `XML Export`

---

## Features

- Simulated Cl@ve PIN authentication
- Multi-step application flow
- Personal, academic and financial forms
- DNI/NIE and email validation
- Required field validation
- Progress indicator
- Scholarship eligibility calculation
- Final application review
- XML file generation
- File save dialog
- Keyboard interaction using Enter
- Reusable Swing UI components

---

## Tech Stack

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Java-Swing-5382A1?style=flat-square)
![XML](https://img.shields.io/badge/Data-XML-0060AC?style=flat-square)

`Java` · `Swing` · `OOP` · `XML` · `File I/O` · `Form Validation`

---

## Screens

<p align="center">
  <img src="docs/screens/clave-pin.png" width="45%" alt="Cl@ve PIN">
  <img src="docs/screens/personal-data.png" width="45%" alt="Personal data form">
</p>

<p align="center">
  <img src="docs/screens/financial-data.png" width="45%" alt="Financial data form">
  <img src="docs/screens/review.png" width="45%" alt="Application review">
</p>

---

## How it works

The user starts with information about the scholarship and who can apply.

After the simulated Cl@ve PIN access, the application collects the required information across three stages:

**Personal data**  
Contact and identification information.

**Academic data**  
Study centre, qualification and expected graduation year.

**Financial data**  
Household income and family information used by the eligibility calculation.

Before saving the application, the user can review everything and see the final **APTO / NO APTO** result.

The confirmed application can then be exported as an XML file.

---

## Project Structure

```text
src/
├── app/
│   └── Main.java
│
├── model/
│   ├── DatosPersonales.java
│   ├── DatosAcademicos.java
│   ├── DatosFinancieros.java
│   └── SolicitudBeca.java
│
├── ui/
│   ├── InicioFrame.java
│   ├── LoginClavePinDialog.java
│   ├── DatosPersonalesFrame.java
│   ├── DatosAcademicosFrame.java
│   ├── DatosFinancierosFrame.java
│   └── ResumenConfirmacionFrame.java
│
└── util/
    ├── Animations.java
    ├── NeoProgressBar.java
    ├── NeoUI.java
    ├── ProgressCalculator.java
    ├── Validation.java
    └── XmlWriter.java# Portal de Becas – Estado (España)

A Java Swing desktop application that simulates the process of applying for a Spanish state scholarship.

The project was created as part of my **Interface Development** studies, with a focus on building a clear multi-step experience around forms, validation, user feedback and structured data export.

> **Note:** This is an educational project. It is not affiliated with the Spanish Government and does not connect to the real Cl@ve or scholarship systems.

---

## Preview

<!-- Replace this path with the final screenshot location in the repository -->
![Portal de Becas – Home screen](docs/preview-home.png)

---

## About the project

Portal de Becas guides the user through a complete scholarship application flow, from an introductory screen and simulated Cl@ve PIN access to the final review and XML export.

Instead of presenting the application as one long form, I split the process into smaller steps so the user always knows what information is required and how far they are through the application.

The flow covers:

1. Home and scholarship information
2. Simulated Cl@ve PIN access
3. Personal information
4. Academic information
5. Financial and household information
6. Eligibility check
7. Review and confirmation
8. XML export

---

## Main features

### Guided application flow

The process is divided into separate screens for personal, academic and financial information, with Back and Next actions to keep navigation predictable.

A progress indicator follows the user through the application and reaches 100% on the final review screen.

### Form validation

The application validates the information before allowing the user to continue.

Some of the checks include:

- Required fields
- Spanish DNI/NIE format
- Email format
- Six-digit PIN
- Numeric financial information
- Required academic information

Invalid fields provide visual feedback and a clear error message instead of allowing the user to continue with incomplete data.

### Simulated Cl@ve PIN access

The application includes a simplified Cl@ve PIN login flow using:

- DNI / NIE
- Six-digit PIN

This is only a simulation created for the project and does not communicate with the official Cl@ve service.

### Scholarship eligibility

Financial information is used to calculate a simplified eligibility result.

For this educational version, the application uses a fixed household income threshold of **€15,000** and returns one of two results:

- `APTO`
- `NO APTO`

The result is displayed before the application is confirmed.

### Review before submission

Before saving the application, users can review the information entered across:

- Personal data
- Academic data
- Financial data
- Eligibility result

The review area is scrollable so the complete application remains accessible within the desktop window.

### XML export

Once the application is confirmed, the user can select a destination and save the application as a structured XML document.

The generated file contains:

- Personal information
- Academic information
- Financial information
- Eligibility result
- Generation date and time

---

## UX and interface considerations

Although this was primarily a development project, I also paid attention to how the application behaves from the user's point of view.

Some of the decisions included:

- Breaking a long administrative process into smaller steps
- Keeping primary and secondary actions visually consistent
- Showing progress throughout the application
- Preventing users from advancing with incomplete information
- Using clear validation and error messages
- Supporting Enter as a primary keyboard action
- Keeping form fields large and well spaced
- Maintaining a consistent visual system across screens

The goal was to make an administrative process feel structured and understandable rather than overwhelming.

---

## Tech stack

- **Java**
- **Java Swing**
- **Java JDK 17+**
- **XML**
- **Object-Oriented Programming**
- **Custom Swing components**
- **File I/O**
- **Form validation**

---

## Project structure

```text
PortalBecasEstados
│
└── src
    │
    ├── app
    │   └── Main.java
    │
    ├── model
    │   ├── DatosAcademicos.java
    │   ├── DatosFinancieros.java
    │   ├── DatosPersonales.java
    │   └── SolicitudBeca.java
    │
    ├── resources
    │   └── img
    │
    ├── ui
    │   ├── InicioFrame.java
    │   ├── LoginClavePinDialog.java
    │   ├── DatosPersonalesFrame.java
    │   ├── DatosAcademicosFrame.java
    │   ├── DatosFinancierosFrame.java
    │   └── ResumenConfirmacionFrame.java
    │
    └── util
        ├── Animations.java
        ├── BackgroundImagePanel.java
        ├── HeroPanel.java
        ├── NeoProgressBar.java
        ├── NeoUI.java
        ├── ProgressCalculator.java
        ├── Validation.java
        └── XmlWriter.java
