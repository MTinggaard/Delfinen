package domainmodel;

public class Treasurer {
    private SwimClub swimClub;

    public Treasurer(SwimClub swimClub) {
        this.swimClub = swimClub;
    }

    public double getMembershipFee(Member member) {
        return member.getMemberShipFee().getPrice();
    }

    public boolean getPaidinfo(Member member) {
        return member.getMemberShipFee().getPaidInfo();
    }

    public boolean setMemberPayed(Member member) {
        member.getMemberShipFee().setIsPaid();
        return true;
    }

    public double getExpectedTotalMemberShipFee() {
        double sumOfMembershipFee = 0;
        for (Member member : swimClub.getMembers()) {
            sumOfMembershipFee += getMembershipFee(member);
        }

        return sumOfMembershipFee;
    }

    public double getAmountOwed(Member member) {
        if (!getPaidinfo(member)) {
        return getMembershipFee(member);
        }
        else{ return 0; }
    }

    public void startNewFeeYear(){
        for (Member member : swimClub.getMembers()) {
            member.getMemberShipFee().resetPaid();
        }

    }
}
