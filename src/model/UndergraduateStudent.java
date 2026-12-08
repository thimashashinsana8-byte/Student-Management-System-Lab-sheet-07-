package model;

public class UndergraduateStudent extends Student implements FeeCalculable{
    private int creditsRegistered;
    public UndergraduateStudent(String studentId,String name,double baseFee,int creditsRegistered) throws InvalidStudentException{
        super(studentId, name, baseFee);
        setCreditsRegistered(creditsRegistered);
    }

    public void setCreditsRegistered(int creditsRegistered) throws InvalidStudentException{
        if(creditsRegistered<1 || creditsRegistered>24){
            throw new InvalidStudentException("creditsRegistered should be between 1 and 24.");
        }
        this.creditsRegistered = creditsRegistered;
    }

    public int getCreditsRegistered() {
        return creditsRegistered;
    }

    @Override
    public String getAdditionalDetails() {
        return  creditsRegistered+" credits";
    }

    @Override
    public double calculateTotalFee() {
        return getBaseFee()+(creditsRegistered*25.0);
    }
}
