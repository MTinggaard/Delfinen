package domainmodel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static domainmodel.RegistrationOutcome.*;
import static domainmodel.SwimDisciplin.BUTTERFLY;
import static domainmodel.SwimDisciplin.CRAWL;
import static org.junit.jupiter.api.Assertions.*;

public class TrainerTest {
    private SwimClub swimClub;
    private Chairman Chairman;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        swimClub = new SwimClub("Delfinen");
        Chairman = new Chairman(swimClub);
        trainer = new Trainer(swimClub);
    }

    @Test
    void competitive17IsJunior() {
        // Arrange
        Member member = Chairman.createMember("Anna", LocalDate.now().minusYears(17),
                MemberType.COMPETITIVE, new ArrayList<>());

        // Assert
        assertTrue(trainer.getJuniorMembers().contains(member));
        assertFalse(trainer.getSeniorMembers().contains(member));
    }

    @Test
    void competitive18IsSenior() {

        // Arrange
        Member member = Chairman.createMember("Kristian", LocalDate.now().minusYears(18),
                MemberType.COMPETITIVE, new ArrayList<>());

        // Assert
        assertFalse(trainer.getJuniorMembers().contains(member));
        assertTrue(trainer.getSeniorMembers().contains(member));
    }

    @Test
    void exerciserNoTeam() {

        // Arrange
        Member member = Chairman.createMember("Filip", LocalDate.now().minusYears(20),
                MemberType.EXERCISEER, new ArrayList<>());

        // Assert
        assertFalse(trainer.getJuniorMembers().contains(member));
        assertFalse(trainer.getSeniorMembers().contains(member));
    }

    @Test
    void passiveNoTeam() {

        // Arrange
        Member member = Chairman.createMember("Torben", LocalDate.now().minusYears(19),
                MemberType.PASSIVE, new ArrayList<>());

        // Assert
        assertFalse(trainer.getJuniorMembers().contains(member));
        assertFalse(trainer.getSeniorMembers().contains(member));
    }

    @Test
    void betterTimeBecomesNewBest() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Torben", LocalDate.now().minusYears(19),
                MemberType.COMPETITIVE, disciplines);

        TrainingResult oldResult = new TrainingResult(CRAWL, 6532, LocalDate.now().minusDays(7));
        trainer.registerResult(member, oldResult);

        TrainingResult newResult = new TrainingResult(CRAWL, 6410, LocalDate.now());
        RegistrationOutcome outcome = trainer.registerResult(member, newResult);
        assertEquals(NEW_BEST, outcome);

        assertEquals(6410, member.getTrainingResultFor(CRAWL).getTime());
        assertEquals(LocalDate.now(), member.getTrainingResultFor(CRAWL).getDate());
    }

    @Test
    void worseTimeIsNotNewBest() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Filip", LocalDate.now().minusYears(19),
                MemberType.COMPETITIVE, disciplines);

        TrainingResult oldResult = new TrainingResult(CRAWL, 6532, LocalDate.now().minusDays(7));
        trainer.registerResult(member, oldResult);

        TrainingResult newResult = new TrainingResult(CRAWL, 6650, LocalDate.now());
        RegistrationOutcome outcome = trainer.registerResult(member, newResult);
        assertEquals(NOT_BETTER, outcome);

        assertEquals(6532, member.getTrainingResultFor(CRAWL).getTime());
        assertEquals(LocalDate.now().minusDays(7), member.getTrainingResultFor(CRAWL).getDate());
    }

    @Test
    void sameTimeIsNotNewBest() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Kristian", LocalDate.now().minusYears(19),
                MemberType.COMPETITIVE, disciplines);

        TrainingResult oldResult = new TrainingResult(CRAWL, 6532, LocalDate.now().minusDays(7));
        trainer.registerResult(member, oldResult);

        TrainingResult newResult = new TrainingResult(CRAWL, 6532, LocalDate.now());
        RegistrationOutcome outcome = trainer.registerResult(member, newResult);
        assertEquals(NOT_BETTER, outcome);

        assertEquals(6532, member.getTrainingResultFor(CRAWL).getTime());
        assertEquals(LocalDate.now().minusDays(7), member.getTrainingResultFor(CRAWL).getDate());
    }

    @Test
    void firstTimeBecomesBest() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Kristian", LocalDate.now().minusYears(19),
                MemberType.COMPETITIVE, disciplines);

        TrainingResult newResult = new TrainingResult(CRAWL, 7000, LocalDate.now());
        RegistrationOutcome outcome = trainer.registerResult(member, newResult);
        assertEquals(NEW_BEST, outcome);

        assertEquals(7000, member.getTrainingResultFor(CRAWL).getTime());
        assertEquals(LocalDate.now(), member.getTrainingResultFor(CRAWL).getDate());
    }

    @Test
    void notActiveDisciplineIsRejected() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Kristian", LocalDate.now().minusYears(19),
                MemberType.COMPETITIVE, disciplines);

        TrainingResult newResult = new TrainingResult(BUTTERFLY, 7000, LocalDate.now());
        RegistrationOutcome outcome = trainer.registerResult(member, newResult);
        assertEquals(NOT_ACTIVE, outcome);

        assertNull(member.getTrainingResultFor(BUTTERFLY));
    }

    @Test
    void validCompetitionResultIsRegistered() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Torben", LocalDate.now().minusYears(19),
                MemberType.COMPETITIVE, disciplines);

        CompetitionResult result = new CompetitionResult(CRAWL, 6532, LocalDate.now(), "DM", 1);


        RegistrationOutcome outcome = trainer.registerResult(member, result);


        assertEquals(SUCCESS, outcome);
        assertTrue(member.getCompetitionResults().contains(result));
    }

    @Test
    void exerciserCompetitionResultIsRejected() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Torben", LocalDate.now().minusYears(19),
                MemberType.EXERCISEER, disciplines);

        CompetitionResult result = new CompetitionResult(CRAWL, 6532, LocalDate.now(), "DM", 1);


        RegistrationOutcome outcome = trainer.registerResult(member, result);


        assertEquals(NOT_COMPETITIVE, outcome);
        assertFalse(member.getCompetitionResults().contains(result));
    }

    @Test
    void passiveCompetitionResultIsRejected() {
        ArrayList<SwimDisciplin> disciplines = new ArrayList<>();
        disciplines.add(CRAWL);

        Member member = Chairman.createMember("Torben", LocalDate.now().minusYears(19),
                MemberType.PASSIVE, disciplines);

        CompetitionResult result = new CompetitionResult(CRAWL, 6532, LocalDate.now(), "DM", 1);


        RegistrationOutcome outcome = trainer.registerResult(member, result);


        assertEquals(NOT_COMPETITIVE, outcome);
        assertFalse(member.getCompetitionResults().contains(result));
    }

    @Test
    void invalidPlacementThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new CompetitionResult(CRAWL, 6532, LocalDate.now(), "VM", 0));
    }

    @Test
    void invalidTimeThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new CompetitionResult(CRAWL, 0, LocalDate.now(), "VM", 1));
    }

    @Test
    void unknownMemberNumberIsNotFound() {
        Member member = Chairman.createMember("Torben", LocalDate.now().minusYears(19),
                MemberType.PASSIVE, new ArrayList<>());

        assertNull(swimClub.findMember(999));

    }

    @Test
    void returnsMembersSortedByFastestTimeFirst() {
        SwimClub club = new SwimClub("Test Club");
        Chairman Chairman = new Chairman(club);
        Trainer trainer = new Trainer(club);

        ArrayList<SwimDisciplin> disciplins = new ArrayList<>();
        disciplins.add(CRAWL);

        Member slow = Chairman.createMember("kevin", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);
        Member fast = Chairman.createMember("bob", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);

        TrainingResult slowResult = new TrainingResult(SwimDisciplin.CRAWL, 1500, LocalDate.now());
        trainer.registerResult(slow, slowResult);

        TrainingResult fastResult = new TrainingResult(SwimDisciplin.CRAWL, 1100, LocalDate.now());
        trainer.registerResult(fast, fastResult);

        ArrayList<Member> runners = new ArrayList<>(List.of(slow, fast));

        ArrayList<Member> sorted = trainer.getSortedSwimmers(runners, SwimDisciplin.CRAWL);

        assertEquals(fast, sorted.get(0));
        assertEquals(slow, sorted.get(1));
    }

    @Test
    void onlyTopFiveAreReturnedWhenMoreExist() {
        SwimClub club = new SwimClub("Test Club");
        Chairman Chairman = new Chairman(club);
        Trainer trainer = new Trainer(club);

        ArrayList<SwimDisciplin> disciplins = new ArrayList<>();
        disciplins.add(SwimDisciplin.CRAWL);

        Member r1 = Chairman.createMember("Anna", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);
        Member r2 = Chairman.createMember("Bo", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);
        Member r3 = Chairman.createMember("Carla", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);
        Member r4 = Chairman.createMember("Dan", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);
        Member r5 = Chairman.createMember("Eva", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);
        Member r6 = Chairman.createMember("Finn", LocalDate.now().minusYears(20), MemberType.COMPETITIVE, disciplins);

        trainer.registerResult(r1, new TrainingResult(CRAWL, 1000, LocalDate.now()));
        trainer.registerResult(r2, new TrainingResult(CRAWL, 1100, LocalDate.now()));
        trainer.registerResult(r3, new TrainingResult(CRAWL, 1200, LocalDate.now()));
        trainer.registerResult(r4, new TrainingResult(CRAWL, 1300, LocalDate.now()));
        trainer.registerResult(r5, new TrainingResult(CRAWL, 1400, LocalDate.now()));
        trainer.registerResult(r6, new TrainingResult(CRAWL, 1500, LocalDate.now())); // langsomst

        ArrayList<Member> allMembers = new ArrayList<>(List.of(r1, r2, r3, r4, r5, r6));

        ArrayList<Member> top = trainer.getTop5(allMembers, CRAWL);

        assertEquals(5, top.size());
        assertFalse(top.contains(r6));
    }
}