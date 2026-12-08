package domainmodel;

import java.util.ArrayList;

public class Trainer {
    private SwimClub swimClub;

    public Trainer(SwimClub swimClub) {
        this.swimClub = swimClub;
    }

    public ArrayList<Member> getMembersWithTrainigTIme(ArrayList<Member> members, SwimDisciplin swimtype) {
        ArrayList<Member> membersWithTrainingTime = new ArrayList<>();
        for (Member member : members) {
            if (member.getTrainingResultFor(swimtype) != null) {
                membersWithTrainingTime.add(member);
            }
        }
        return membersWithTrainingTime;
    }
    public ArrayList<Member> getSortedSwimmers(ArrayList<Member> members, SwimDisciplin swimtype) {
        ArrayList<Member> runnersWithTime = getMembersWithTrainigTIme( members , swimtype );
        runnersWithTime.sort(new TrainingTimeComparator(swimtype));
        return runnersWithTime;
    }
    public ArrayList<Member> getTop5(ArrayList<Member> members, SwimDisciplin swimType) {
        ArrayList<Member> sortedmembers = getSortedSwimmers(members, swimType);
        int limit = Math.min(5, sortedmembers.size());
        return new ArrayList<>(sortedmembers.subList(0, limit));
    }
    public ArrayList<Member> getTop5Seniors(SwimDisciplin swimtypes){
        return getTop5(getSeniorMembers(),swimtypes);
    }
    public ArrayList<Member> getTop5Junior(SwimDisciplin swimtype){
        return getTop5(getJuniorMembers(),swimtype);
    }

    public RegistrationOutcome registerResult(Member member, TrainingResult newResult) {
        if (member.getMemberType() != MemberType.COMPETITIVE) {
            return RegistrationOutcome.NOT_COMPETITIVE;
        }
        return member.registerResult(newResult);
    }

    public RegistrationOutcome registerResult(Member member, CompetitionResult newResult) {
        if (member.getMemberType() != MemberType.COMPETITIVE) {
            return RegistrationOutcome.NOT_COMPETITIVE;
        }
        return member.registerResult(newResult);
    }

    public ArrayList<Member> getJuniorMembers() {
        ArrayList<Member> juniorMembers = new ArrayList<>();

        for (Member member : swimClub.getMembers()) {
            if (member.getMemberType() == MemberType.COMPETITIVE && member.getAge() < 18) {
                juniorMembers.add(member);
            }
        }
        return juniorMembers;
    }

    public ArrayList<Member> getSeniorMembers() {
        ArrayList<Member> seniorMembers = new ArrayList<>();

        for (Member member : swimClub.getMembers()) {
            if (member.getMemberType() == MemberType.COMPETITIVE && member.getAge() >= 18) {
                seniorMembers.add(member);
            }
        }
        return seniorMembers;
    }
}
