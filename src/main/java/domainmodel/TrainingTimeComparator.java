package domainmodel;

import java.util.Comparator;

public class TrainingTimeComparator implements Comparator<Member> {

    private SwimDisciplin swimtype;

    public TrainingTimeComparator(SwimDisciplin swimtype) {
        this.swimtype = swimtype;
    }


        @Override
        public int compare(Member member1, Member member2){
            int time1 = member1.getTrainingResultFor(swimtype).getTime();
            int time2 = member2.getTrainingResultFor(swimtype).getTime();
            return Integer.compare(time1, time2);
        }


}
