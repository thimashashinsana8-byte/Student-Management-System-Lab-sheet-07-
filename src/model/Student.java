package model;

public abstract class Student {
    private String studentId;
    private String name;
    private double baseFee;

    public Student(String studentId,String name,double baseFee) throws InvalidStudentException{
        setStudentId(studentId);
        setName(name);
        setBaseFee(baseFee);
    }

    public void setStudentId(String studentId) throws InvalidStudentException {
        if(studentId==null || studentId.isBlank()){
            throw new InvalidStudentException("Student ID can not be blank.");
        }
            this.studentId = studentId;
    }

    public void setName(String name)throws InvalidStudentException {
        if(name== null || name.isBlank()){
            throw new InvalidStudentException("Student name can not be blank.");
        }
        this.name = name;
    }

    public void setBaseFee(double baseFee) throws InvalidStudentException {
        if(baseFee<=0){
            throw new InvalidStudentException("Base fee can not be negative.");
        }
        this.baseFee = baseFee;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public abstract String getAdditionalDetails();
}



