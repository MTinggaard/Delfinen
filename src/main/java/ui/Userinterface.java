package ui;

import domainmodel.*;

import java.io.FileNotFoundException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.time.format.DateTimeFormatter;

import static domainmodel.MemberType.EXERCISEER;
import static domainmodel.SwimDisciplin.*;

public class Userinterface {
    private Scanner scanner = new Scanner(System.in);
    private Controller controller = new Controller();
    private boolean running = true;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    public void startProgram() {
        System.out.println("Velkommen til Delfinen svømmeklub!");
        loadMembers();
        while (running) {


            System.out.println("1. Login");
            System.out.println("2. Luk program");

            String choice = scanner.nextLine();
            switch (choice) {
                case "2" -> running = false;
                case "1" -> {
                    System.out.println("Login:");
                    System.out.print("Brugernavn: ");
                    String username = scanner.nextLine().strip().toLowerCase();

                    System.out.print("Password: ");
                    String password = scanner.nextLine().strip();
                    System.out.println();

                    controller.setLoggedInUser(username, password);

                    switch (controller.getLoggedInUser()) {
                        case CHAIRMAN -> showChairmanMenu();
                        case TREASURER -> showTreasurerMenu();
                        case TRAINER -> showTrainerMenu();
                        default -> System.out.println("Ugyldigt login. Prøv igen.");
                    }
                }
                default -> System.out.println("Ugyldigt valg");
            }

        }
        saveMembersIfChanged();
    }

    private void showTrainerMenu() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("========== TRÆNER ==========");
            System.out.println("1: Registrer et trænings resultat");
            System.out.println("2: Registrer et stævne resultat");
            System.out.println("3: Se juniorholdet");
            System.out.println("4: Se seniorholdet");
            System.out.println("5: Se svømmerens resultater");
            System.out.println("6: se top 5 inden for en diciplin");
            System.out.println("0: Log ud");


            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> registerTrainingTime();
                case "2" -> registerCompetitionResult();
                case "3" -> showJuniorTeam();
                case "4" -> showSeniorTeam();
                case "5" -> showSwimmerResults();
                case "6" -> showTop5();
                case "0" -> inMenu = false;
                default -> System.out.println("Ugyldigt valg");
            }
        }
    }

    public void showTop5() {
        SwimDisciplin valgt = null;
        System.out.println("Vælg en Diciplin");
        System.out.println("1: Crawl");
        System.out.println("2: Bryst");
        System.out.println("3: Rygsvømning");
        System.out.println("4: Butterfly");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> valgt = CRAWL;
            case "2" -> valgt = BREASTSTROKE;
            case "3" -> valgt = BACKSTROKE;
            case "4" -> valgt = BUTTERFLY;
            default -> System.out.println("Du skal skrive et tal");
        }
        System.out.println("hvilket hold vil du se");
        System.out.println("1: Top 5 for junior");
        System.out.println("2: Top 5 for senior");
        String choice1 = scanner.nextLine().trim();
        switch (choice1) {
            case "1" -> {
                if (!controller.getTop5Junior(valgt).isEmpty()) {

                for (Member member : controller.getTop5Junior(valgt)) {
                    SwimResult result = member.getTrainingResultFor(valgt);
                    System.out.println(member.getName() + ": " + formatTime(result.getTime()) + ": " + result.getDate());
                }
                }else{
                    System.out.println("Der er ikke nogle registrert tider inde for denne diciplin");
                }
            }
            case "2" -> { if(!controller.getTop5Senior(valgt).isEmpty()){
                for (Member member : controller.getTop5Senior(valgt)) {
                    SwimResult result = member.getTrainingResultFor(valgt);
                    System.out.println(member.getName() + ": " + formatTime(result.getTime()) + ": " + result.getDate());
                }}else{
                System.out.println("Der er ikke nogle registreret tider inden for den disciplin");
            }
            }
            default -> System.out.println("Du skal skrive et tal");
        }
    }


    public void showJuniorTeam() {
        ArrayList<Member> members = controller.getJuniorMembers();

        if (members.isEmpty()) {
            System.out.println("Der er ingen registrerede juniore");
        } else {
            System.out.printf("%-6s %-20s %-10s %s%n", "Nr.", "Navn", "Alder", "Discipliner");
            System.out.println("-----------------------------------------------------------");

            for (Member member : members) {
                System.out.printf("%-6d %-20s %-10s %s%n", member.getMemberNumber(), member.getName(), member.getAge() + " år", member.getSwimDisciplin());
            }
            System.out.println();
        }
    }

    public void showSeniorTeam() {
        ArrayList<Member> members = controller.getSeniorMembers();

        if (members.isEmpty()) {
            System.out.println("Der er ingen registrerede seniore");
        } else {
            System.out.printf("%-6s %-20s %-10s %s%n", "Nr.", "Navn", "Alder", "Discipliner");
            System.out.println("-----------------------------------------------------------");

            for (Member member : members) {
                System.out.printf("%-6d %-20s %-10s %s%n", member.getMemberNumber(), member.getName(), member.getAge() + " år", member.getSwimDisciplin());
            }
            System.out.println();
        }
    }

    private void showChairmanMenu() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("========== FORMAND ==========");
            System.out.println("1: Opret medlem");
            System.out.println("2: Se alle medlemmer");
            System.out.println("0: Log ud");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> createMember();
                case "2" -> showMemberList();
                case "0" -> inMenu = false;
                default -> System.out.println("Ugyldigt valg");
            }
        }
    }

    private void createMember() {
        System.out.println("Udfyld følgende for at tilføje et medlem: Navn, fødselsdato, medlemskabstype, discipliner hvis det en konkurrencesvømmer");
        String name;
        LocalDate birthdate;
        MemberType memberType = MemberType.PASSIVE;
        ;
        SwimDisciplin swimDisciplin;

        // Name input
        while (true) {
            System.out.print("Navn: ");
            name = scanner.nextLine();
            if (name.isBlank()) {
                System.out.println("Navn må ikke være tomt. Prøv igen");
            } else break;
        }

        // Birthdate input
        while (true) {
            birthdate = readDate("Fødselsdato (\"dd-mm-åååå\"): ");
            if (birthdate.isAfter(LocalDate.now())) {
                System.out.println("Fødselsdatoen kan ikke være i fremtiden. Prøv igen");
            } else if (birthdate.isBefore(LocalDate.now().minusYears(100))) {
                System.out.println("Du for gammel til den her klub");
            } else break;
        }

        // MemberType input
        boolean ask = true;
        while (ask) {
            System.out.println("Vælg medlemstype:");
            System.out.println("\t1. Passiv");
            System.out.println("\t2. Motonist");
            System.out.println("\t3. Konkurrencesvømmer");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    memberType = MemberType.PASSIVE;
                    ask = false;
                }
                case "2" -> {
                    memberType = EXERCISEER;
                    ask = false;
                }
                case "3" -> {
                    memberType = MemberType.COMPETITIVE;
                    ask = false;
                }
                default -> {
                    System.out.println("Ugyldigt svar: " + choice);
                    System.out.println("Dit svar skal være enten 1, 2 eller 3");
                }
            }
        }
        ArrayList<SwimDisciplin> swimDiscipline = new ArrayList<>();
        if (memberType == MemberType.COMPETITIVE) {
            while (true) {
                System.out.println("Vælg discipliner svømmeren konkurrere i: ");
                System.out.println("1. Crawl");
                System.out.println("2. Brystsvømning");
                System.out.println("3. Rygcrawl");
                System.out.println("4. Butterfly");
                System.out.println("Indtast numre adskilt af komma (Eksempel 1, 3, 4): ");
                String input = scanner.nextLine();
                String[] choices = input.split(",");
                for (String choice : choices) {
                    choice = choice.strip();
                    if (choice.equals("1")) {
                        swimDiscipline.add(SwimDisciplin.CRAWL);
                    }
                    if (choice.equals("2")) {
                        swimDiscipline.add(BREASTSTROKE);
                    }
                    if (choice.equals("3")) {
                        swimDiscipline.add(SwimDisciplin.BACKSTROKE);
                    }
                    if (choice.equals("4")) {
                        swimDiscipline.add(SwimDisciplin.BUTTERFLY);
                    }
                }
                if (!swimDiscipline.isEmpty()) {
                    break;
                } else System.out.println("En konkurrencesvømmer skal mindst have en disciplin. Prøv igen");
            }
        }
        try {
            Member newMember = controller.createMember(name, birthdate, memberType, swimDiscipline);
            System.out.println("Medlem oprettet:");
            System.out.println(" - Medlemsnummer: " + newMember.getMemberNumber());
            System.out.println(" - Navn: " + newMember.getName());
            System.out.println(" - Fødselsdato: " + newMember.getBirthdate().format(formatter));
            System.out.println(" - Medlemstype: " + newMember.getMemberType());
            if (newMember.getMemberType() == MemberType.COMPETITIVE) {
                System.out.print(" - Svømmediscipliner: ");
                System.out.println(newMember.getSwimDisciplin().toString().replace("[", "").replace("]", ""));
            }
            System.out.println();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return LocalDate.now();
            }

            try {
                return LocalDate.parse(input, formatter);
            } catch (DateTimeParseException e) {
                System.out.println("\"" + input + "\" er ikke et gyldigt datoformat. Prøv igen.");
            }
        }
    }

    private void showTreasurerMenu() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("========== Kasserer ==========");
            System.out.println("1. Se alle medlemmers betaling");
            System.out.println("2. set medlemmer til betalt");
            System.out.println("3. Se forventet indtægt.");
            System.out.println("4. Se hvem der skylder penge.");
            System.out.println("5. Start nyt kontigentår.");
            System.out.println("0. Log ud");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showMembershipFees();
                case "2" -> editPayment();
                case "3" -> getExpectedTotalMemberShipFee();
                case "4" -> showMemberWithDebt();
                case "5" -> startNewPaymentYear();
                case "0" -> inMenu = false;
                default -> System.out.println("Den kommando kendes ikke");
            }
        }
    }

    public void showMemberList() {
        ArrayList<Member> members = controller.getMemberList();

        if (members.isEmpty()) {
            System.out.println("Der er ingen registrerede medlemmer");
        } else {
            System.out.printf("%-6s %-20s %-10s %-10s %-20s%n", "Nr.", "Navn", "Alder", "Hold", "Type");
            System.out.println("-----------------------------------------------------------");

            for (Member member : members) {
                String seniorOrJunior;
                String memberType;
                if (controller.isJunior(member)) {
                    seniorOrJunior = "Junior";
                } else {
                    seniorOrJunior = "Senior";
                }

                if (member.getMemberType() == MemberType.PASSIVE) {
                    memberType = "Passiv";
                } else if (member.getMemberType() == EXERCISEER) {
                    memberType = "Motionist";
                } else {
                    memberType = "Konkurrencesvømmer";
                }
                System.out.printf("%-6d %-20s %-10s %-10s %-20s%n", member.getMemberNumber(), member.getName(), member.getAge() + " år", seniorOrJunior, memberType);
            }
            System.out.println();
        }
    }

    public void showMembershipFees() {
        for (Member member : controller.getMemberList()) {
            System.out.println(member.getName() + " (" + member.getMemberNumber() + "): " + controller.getMemberShipFee(member) + " kr. har de betalt : " + translatePaid(controller.getPaidInfo(member)));
        }
    }

    public void editPayment() {
        boolean fundet = false;
        Member chosenMember = null;
        System.out.println("Søg for et medlem med medlems id");
        int memberShipNumber = scanner.nextInt();
        scanner.nextLine();
        for (Member member : controller.getMemberList()) {
            if (member.getMemberNumber() == memberShipNumber) {
                chosenMember = member;
                fundet = true;
            }
        }
        if (!fundet) {
            System.out.println("Findes ikke et medlem med det medlems nummer");
        }
        if (fundet) {
            System.out.println("Du har valgt " + chosenMember.getName() + ". Medlemsid: " + chosenMember.getMemberNumber() + ". " + controller.getMemberShipFee(chosenMember) + "Kr : " + translatePaid(controller.getPaidInfo(chosenMember)));
            System.out.println("Vil du ændre hans status til betalt (ja/nej)");
            String command = scanner.nextLine().toLowerCase().trim();
            switch (command) {
                case "ja" -> controller.setMemberHasPayed(chosenMember);
                case "nej" -> System.out.println("Ingenting er blevet ændret");
                default -> System.out.println("Den kommando kan ikke bruges");
            }
            System.out.println(chosenMember.getName() + ". " + chosenMember.getMemberNumber() + ". " + controller.getMemberShipFee(chosenMember) + "kr : " + translatePaid(controller.getPaidInfo(chosenMember)));
        }


    }

    public int convertTimeToHundredths(String timeText) {
        String[] parts = timeText.split(":");
        int minutes = Integer.parseInt(parts[0]);
        String[] secondParts = parts[1].split("\\.");
        int seconds = Integer.parseInt(secondParts[0]);
        int hundredths = Integer.parseInt(secondParts[1]);

        return minutes * 6000 + seconds * 100 + hundredths;
    }

    private String formatTime(int totalHundredths) {
        int minutes = totalHundredths / 6000;
        int seconds = (totalHundredths % 6000) / 100;
        int hundredths = totalHundredths % 100;

        return String.format("%d:%02d.%02d", minutes, seconds, hundredths);
    }

    private void registerTrainingTime() {

        showMemberList();
        Member member = null;
        while (member == null) {
            System.out.println("Indtast medlemsnummer:");
            int memberNumber;

            try {
                memberNumber = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Du skal indtaste et gyldigt medlemsnummer.");
                continue;
            }

            Member found = controller.findMember(memberNumber);
            if (found == null) {
                System.out.println("Der findes intet medlem med det nummer. Prøv igen.");

            } else if (found.getMemberType() != MemberType.COMPETITIVE) {
                System.out.println("Dette medlem er ikke konkurrenceudøver. Prøv igen");

            } else {
                member = found;
            }

        }

        SwimDisciplin disciplin = null;
        while (disciplin == null) {
            System.out.println("Vælg disciplin:");
            System.out.println("1. Crawl");
            System.out.println("2. Brystsvømning");
            System.out.println("3. Rygcrawl");
            System.out.println("4. Butterfly");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> disciplin = SwimDisciplin.CRAWL;
                case "2" -> disciplin = SwimDisciplin.BREASTSTROKE;
                case "3" -> disciplin = SwimDisciplin.BACKSTROKE;
                case "4" -> disciplin = SwimDisciplin.BUTTERFLY;
                default -> System.out.println("Ugyldigt valg. Skriv 1, 2, 3 eller 4.");
            }
        }

        int time = 0;

        time = askResult();

        LocalDate date = readDate("Dato (dd-mm-åååå), eller tryk Enter for i dag: ");


        TrainingResult result = new TrainingResult(disciplin, time, date);
        RegistrationOutcome outcome = controller.registerResult(member, result);

        switch (outcome) {
            case NEW_BEST -> System.out.println("Nye bedste tid: " + formatTime(time));
            case NOT_BETTER -> System.out.println("Tiden er ikke en ny bedste tid.");
            case NOT_ACTIVE ->
                    System.out.println("Svømmeren er ikke aktiv i den disciplin. Tiden er ikke registreret.");
            case NOT_COMPETITIVE ->
                    System.out.println("Medlemmet er ikke konkurrencesvømmer. Tiden er ikke registreret.");
        }
    }

    private void showSwimmerResults() {

        showMemberList();
        Member member = null;
        while (member == null) {
            System.out.println("Indtast medlemsnummer:");
            int memberNumber;

            try {
                memberNumber = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Du skal indtaste et gyldigt medlemsnummer.");
                continue;
            }

            Member found = controller.findMember(memberNumber);
            if (found == null) {
                System.out.println("Der findes intet medlem med det nummer. Prøv igen.");

            } else if (found.getMemberType() != MemberType.COMPETITIVE) {
                System.out.println("Dette medlem er ikke konkurrenceudøver. Prøv igen");

            } else {
                member = found;
            }
        }
        for (SwimDisciplin disciplin : member.getSwimDisciplin()) {
            TrainingResult best = member.getTrainingResultFor(disciplin);

            if (best == null) {
                System.out.println(disciplin + ": Ingen tid endnu");

            } else {
                System.out.println("Disciplin: " + disciplin);
                System.out.println("Tid: " + formatTime(best.getTime()));
                System.out.println("Dato: " + best.getDate());

            }
        }
        System.out.println("Stævneresultater:");

        if (member.getCompetitionResults().isEmpty()) {
            System.out.println("Svømmeren har ikke stævneresultater");
        } else {
            for (CompetitionResult result : member.getCompetitionResults()) {
                System.out.println(result.getCompetitionName() + ", " + result.getDate() + ", " + result.getDiscipline() + ", " + result.getPlacement() + ".plads, " + formatTime(result.getTime()));
            }
        }
    }

    private void registerCompetitionResult() {

        showMemberList();
        Member member = null;
        while (member == null) {
            System.out.println("Indtast medlemsnummer:");
            int memberNumber = Integer.parseInt(scanner.nextLine());

            Member found = controller.findMember(memberNumber);
            if (found == null) {
                System.out.println("Der findes intet medlem med det nummer. Prøv igen.");

            } else if (found.getMemberType() != MemberType.COMPETITIVE) {
                System.out.println("Dette medlem er ikke konkurrenceudøver. Prøv igen");

            } else {
                member = found;
            }
        }

        String competitionName;
        while (true) {
            System.out.print("Skriv stævnets navn: ");
            competitionName = scanner.nextLine();
            if (!competitionName.isBlank()) {
                break;
            }
        }

        SwimDisciplin disciplin = null;
        while (disciplin == null) {
            System.out.println("Vælg disciplin:");
            System.out.println("1. Crawl");
            System.out.println("2. Brystsvømning");
            System.out.println("3. Rygcrawl");
            System.out.println("4. Butterfly");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> disciplin = SwimDisciplin.CRAWL;
                case "2" -> disciplin = SwimDisciplin.BREASTSTROKE;
                case "3" -> disciplin = SwimDisciplin.BACKSTROKE;
                case "4" -> disciplin = SwimDisciplin.BUTTERFLY;
                default -> System.out.println("Ugyldigt valg. Skriv 1, 2, 3 eller 4.");
            }
        }

        int time;
        time = askResult();

        int placement;
        while (true) {
            try {
                System.out.print("Indtast placering i talformat: ");
                placement = Integer.parseInt(scanner.nextLine());
                if (placement < 1) {
                    throw new IllegalArgumentException("Svømmerens placering må ikke være negativt");
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Du skal indtaste et tal");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        LocalDate date = readDate("Dato (dd-mm-åååå), eller tryk Enter for i dag: ");

        CompetitionResult result = new CompetitionResult(disciplin, time, date, competitionName, placement);
        RegistrationOutcome outcome = controller.registerResult(member, result);

        switch (outcome) {
            case NOT_ACTIVE ->
                    System.out.println("Svømmeren er ikke aktiv i den disciplin. Tiden er ikke registreret.");
            case NOT_COMPETITIVE ->
                    System.out.println("Medlemmet er ikke konkurrencesvømmer. Tiden er ikke registreret.");
            case SUCCESS -> System.out.println("Tid registreret: " + formatTime(time));
        }
    }

    public int askResult() {
        int time = 0;

        while (true) {
            try {
                System.out.println("Indtast tid, fx 1:05.32:");
                time = convertTimeToHundredths(scanner.nextLine().trim());
                if (time < 1) {
                    System.out.println("Tiden skal være større end 0. Prøv igen");
                    continue;
                }
                return time;
            } catch (IndexOutOfBoundsException | NumberFormatException e) {
                System.out.println("Ugyldigt input. Prøv igen, fx 1:05.32");
            }
        }
    }

    public String translatePaid(boolean isPaid) {
        return isPaid ? "betalt" : "ikke betalt";
    }

    private void loadMembers() {
        try {
            int count = controller.loadMembers();
            System.out.println(count + " medlem(er) er indlæst.");
            int skipped = controller.getSkippedLineCount();
            if (skipped > 0) {
                System.out.println("Advarsel: " + skipped + " linje(r) i filen kunne ikke læses og er sprunget over.");
            }
        } catch (FileNotFoundException e) {
            System.out.println("Der er ingen gemt filmsamling endnu – du starter med en tom samling.");
        }
    }

    public void saveMembersIfChanged() {
        try {
            if (controller.saveMembersIfChanged()) {
                System.out.println("Medlemslisten er gemt");
            } else System.out.println("Ingen ændringer at gemme");
        } catch (FileNotFoundException e) {
            System.out.println("Medlemslisten kunne ikke gemmes: " + e.getMessage());
        }
    }

    public void getExpectedTotalMemberShipFee() {
        System.out.println("Forventet indtægt: " + controller.getExpectedTotalMemberShipFee() + "Kr.");
    }

    public void showMemberWithDebt() {
        ArrayList<Member> members = controller.getMemberList();

        if (members.isEmpty()) {
            System.out.println("Der er ingen registrerede medlemmer");
        } else {
            System.out.printf("%-6s %-20s %-10s %-10s%n", "Nr.", "Navn", "Alder", "Skylder");
            System.out.println("-----------------------------------------------------------");

            for (Member member : members) {

                System.out.printf("%-6d %-20s %-10s %-10s%n", member.getMemberNumber(), member.getName(), member.getAge() + " år", controller.getAmountOwed(member) + " kr");
            }
            System.out.println();
        }
    }

    private void startNewPaymentYear() {
        boolean asking = true;
        while (asking) {
            System.out.println("Er du sikker på, at du vil starte et nyt kontingentår? Alle bliver sat til ikke-betalt.");
            System.out.println("1. Ja");
            System.out.println("2. Nej");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    controller.startNewFeeYear();
                    System.out.println("Nyt kontingentår startet. Alle står som ikke-betalt.");
                    asking = false;
                }
                case "2" -> {
                    System.out.println("Annulleret. Intet er ændret.");
                    asking = false;
                }
                default -> System.out.println("Ugyldigt valg. Skriv 1 eller 2.");
            }
        }


    }
}
