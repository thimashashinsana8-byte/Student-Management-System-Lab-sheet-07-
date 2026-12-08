package controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.FeeCalculable;
import model.InvalidStudentException;
import model.PostgraduateStudent;
import model.Student;
import model.UndergraduateStudent;

public class StudentController {
    private final List<Student> students = new ArrayList<>();

    public List<Student> getStudents() {
        return Collections.unmodifiableList(new ArrayList<>(students));
    }

    public void addStudent(String type, String id, String name, String baseFeeText, String detailText)
            throws InvalidStudentException {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidStudentException("Student ID cannot be blank.");
        }
        String trimmedId = id.trim();
        if (hasStudentWithId(trimmedId)) {
            throw new InvalidStudentException("A student with ID '" + trimmedId + "' already exists.");
        }

        double baseFee = parseBaseFee(baseFeeText);
        Student student = createStudent(type, trimmedId, name, baseFee, detailText);
        students.add(student);
    }

    public void updateStudent(String id, String name, String baseFeeText, String detailText)
            throws InvalidStudentException {
        Student existing = findStudentById(id);
        double baseFee = parseBaseFee(baseFeeText);

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidStudentException("Student name cannot be blank.");
        }

        if (existing instanceof UndergraduateStudent) {
            int credits = parseCredits(detailText);
            UndergraduateStudent ug = new UndergraduateStudent(existing.getStudentId(), name, baseFee, credits);
            replaceStudent(existing, ug);
        } else if (existing instanceof PostgraduateStudent) {
            double researchFee = parseResearchFee(detailText);
            PostgraduateStudent pg = new PostgraduateStudent(existing.getStudentId(), name, baseFee, researchFee);
            replaceStudent(existing, pg);
        } else {
            throw new InvalidStudentException("Unsupported student type.");
        }
    }

    public void deleteStudent(String studentId) throws InvalidStudentException {
        Student target = findStudentById(studentId);
        students.remove(target);
    }

    public double getStudentTotalFee(String studentId) throws InvalidStudentException {
        Student student = findStudentById(studentId);
        if (!(student instanceof FeeCalculable)) {
            throw new InvalidStudentException("Fee calculation is not supported for this student.");
        }
        return ((FeeCalculable) student).calculateTotalFee();
    }

    public Student findStudentById(String studentId) throws InvalidStudentException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new InvalidStudentException("Student ID is required.");
        }
        String targetId = studentId.trim();
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(targetId)) {
                return s;
            }
        }
        throw new InvalidStudentException("No student found with ID '" + targetId + "'.");
    }

    private boolean hasStudentWithId(String id) {
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private void replaceStudent(Student oldStudent, Student updatedStudent) {
        int index = students.indexOf(oldStudent);
        if (index >= 0) {
            students.set(index, updatedStudent);
        }
    }

    private Student createStudent(String type, String id, String name, double baseFee, String detailText)
            throws InvalidStudentException {
        if ("Undergraduate".equalsIgnoreCase(type)) {
            int credits = parseCredits(detailText);
            return new UndergraduateStudent(id, name, baseFee, credits);
        } else if ("Postgraduate".equalsIgnoreCase(type)) {
            double researchFee = parseResearchFee(detailText);
            return new PostgraduateStudent(id, name, baseFee, researchFee);
        } else {
            throw new InvalidStudentException("Invalid student type selected.");
        }
    }

    private double parseBaseFee(String baseFeeText) throws InvalidStudentException {
        if (baseFeeText == null || baseFeeText.trim().isEmpty()) {
            throw new InvalidStudentException("Base fee is required.");
        }
        try {
            return Double.parseDouble(baseFeeText.trim());
        } catch (NumberFormatException e) {
            throw new InvalidStudentException("Base fee must be a valid number.");
        }
    }

    private int parseCredits(String detailText) throws InvalidStudentException {
        if (detailText == null || detailText.trim().isEmpty()) {
            throw new InvalidStudentException("Credits value is required.");
        }
        try {
            return Integer.parseInt(detailText.trim());
        } catch (NumberFormatException e) {
            throw new InvalidStudentException("Credits must be a valid whole number.");
        }
    }

    private double parseResearchFee(String detailText) throws InvalidStudentException {
        if (detailText == null || detailText.trim().isEmpty()) {
            throw new InvalidStudentException("Research fee is required.");
        }
        try {
            return Double.parseDouble(detailText.trim());
        } catch (NumberFormatException e) {
            throw new InvalidStudentException("Research fee must be a valid number.");
        }
    }
}