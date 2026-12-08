package model;

public class PostgraduateStudent extends Student implements FeeCalculable{
    private double researchFee;

    public PostgraduateStudent(String studentId,String name,double baseFee,double researchFee) throws InvalidStudentException{
        super(studentId, name, baseFee);
        if(researchFee<=0){
            throw new InvalidStudentException("Research fee can not be negative.");
        }
        this.researchFee=researchFee;
    }

    public double getResearchFee() {
        return researchFee;
    }

    @Override
    public double calculateTotalFee() {
        return getBaseFee()+researchFee;
    }

    @Override
    public String getAdditionalDetails() {
        return "Research: $"+researchFee;
    }
}
