# Student Management System (Lab 07)

A Java Swing desktop application for managing enrolled **Undergraduate** and **Postgraduate** students and calculating their semester fees, built for **SENG 12233 – Object Oriented Programming** at the University of Kelaniya.

## Overview

The application separates domain logic, validation, and state management from the Swing user interface:
- **Model (`sms.model`)**: Defines the `Student` abstract base class, `UndergraduateStudent` and `PostgraduateStudent` subclasses, `FeeCalculable` interface, and `InvalidStudentException` custom checked exception.
- **Controller (`sms.controller`)**: `StudentController` manages the student list, parses and validates user input, enforces unique student IDs, and handles add, update, delete, and fee calculation operations.
- **UI (`sms.ui`)**: `StudentFrame` provides the Swing `JFrame` interface with a form panel, read-only table (`DefaultTableModel`), status bar, action buttons, confirmation prompts, and error dialogs.
- **Entry Point (`sms`)**: `Main` launches `StudentFrame` on the Swing Event Dispatch Thread (EDT).

## Semester Fee Rules

| Student Type | Validation Rule | Total Fee Formula |
| :--- | :--- | :--- |
| **Undergraduate** | `creditsRegistered` between `1` and `24` (inclusive) | `baseFee + (creditsRegistered * 25.0)` |
| **Postgraduate** | `researchFee >= 0` | `baseFee + researchFee` |

- Student IDs must be unique and non-blank.
- Student names cannot be blank.
- `baseFee` must be greater than `0`.

## Project Structure

```text
sms/
├── Main.java
├── model/
│   ├── InvalidStudentException.java
│   ├── FeeCalculable.java
│   ├── Student.java
│   ├── UndergraduateStudent.java
│   └── PostgraduateStudent.java
├── controller/
│   └── StudentController.java
└── ui/
    └── StudentFrame.java
