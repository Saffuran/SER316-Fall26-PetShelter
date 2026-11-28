package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import model.Adopter;
import model.Animal;
import model.Shelter;
import model.matching.AgeRangeCheck;
import model.matching.AvailabilityCheck;
import model.matching.HealthCheck;
import model.matching.MatchHandler;
import model.matching.SpeciesCheck;
import model.medical.DentalCleaning;
import model.medical.IntakeExam;
import model.medical.MedicalProcedure;
import model.medical.Microchipping;
import model.medical.Vaccination;
import model.staff.AdoptionCoordinator;
import model.staff.Veterinarian;
import view.ConsoleView;

public class SimulationController {

    //thought I would make it a little more fun for me and chose names based off pokemon
    private static final String[] SPECIES = {
            "Pidgey", "Skitty", "Arcanine", "Eevee", "Growlithe", "Psyduck"
    };

    //simulates like the id's for each animal
    //these line up with SPECIES, so index 0 is Pidgey (#016), index 1 is Skitty (#300), etc.
    private static final int[] DEX_NUMBERS = {16, 300, 59, 133, 58, 54};

    //the different ways a pokemon can show up at the shelter
    private static final String[] INTAKE_SOURCES = {"STRAY", "SURRENDER", "TRANSFER"};

    //adopter names but trainers
    private static final String[] TRAINERS = {"Ash", "Misty", "Brock", "May", "Dawn", "Gary"};

    // I just kind of chose random percentages for each animal that arrives
    // these are all out of 100, so 60 means like a 60% chance it happens that day
    private static final int ARRIVAL_CHANCE = 60;
    private static final int INJURED_CHANCE = 25;
    private static final int ADOPTER_CHANCE = 70;
    private static final int DECORATOR_CHANCE = 50;
    private static final int MAX_AGE = 8;

    //regular degular fields that cover our main portion
    private final Shelter shelter;
    private final ConsoleView view;
    private final Random random;   //the ONE random we use for everything so the seed keeps it the same every run
    private final Veterinarian nurseJoy;
    private final AdoptionCoordinator professorOak;

    //just keeping count of stuff as the days go on
    private int nextId = 1;
    private int adoptions;
    private int failedMatches;

    //standard attributes of the controller method
    public SimulationController(Shelter shelter, ConsoleView view, long seed) {
        this.shelter = shelter;
        this.view = view;
        this.random = new Random(seed);   //same seed = same "random" numbers = same simulation

        //our two staff members, nurse joy does the medical stuff and oak handles adoptions
        this.nurseJoy = new Veterinarian("Nurse Joy");
        this.professorOak = new AdoptionCoordinator("Professor Oak", buildMatchChain());

        //add them to the shelter so it knows who works there
        shelter.addStaff(nurseJoy);
        shelter.addStaff(professorOak);
    }

    /** Chain of Responsibility: each check either rejects the match or passes it to the next check. */
    //we only build this once since the order of checks never changes
    private MatchHandler buildMatchChain() {
        MatchHandler chain = new SpeciesCheck();      //first: is it the pokemon they want?
        chain.setNext(new AgeRangeCheck())            //then: is it in their age range?
                .setNext(new HealthCheck())               //then: is it healthy?
                .setNext(new AvailabilityCheck());        //last: is it actually up for adoption?
        return chain;
    }

    //how we change the first run to this where it's just taking care of the functions in a day, for each day.
    public void run(int days) {
        setupStartingAnimals();   //only happens once before day 1

        for (int day = 1; day <= days; day++) {
            view.showCycle(day);
            handleIntake();       //step 1: maybe a new pokemon shows up
            handleMedical();      //step 2: nurse joy checks on anyone new or still recovering
            handleAdoption();     //step 3: maybe a trainer comes in looking to adopt
        }

        showSummary(days);        //wrap it all up at the end
    }

    /** R1.1: five fixed starting animals. */
    //these are always the same so the shelter isn't empty on day 1
    //a couple start in INTAKE so nurse joy has something to do right away
    // **NOTE TO SELF** when I pick this back up again I will implement a factory for this and trainers so I can
    //make the simulation even better!
    private void setupStartingAnimals() {
        addStartingAnimal(0, 2, "Healthy", "AVAILABLE");   //pidgey
        addStartingAnimal(1, 1, "Healthy", "AVAILABLE");   //skitty
        addStartingAnimal(2, 5, "Healthy", "AVAILABLE");   //arcanine
        addStartingAnimal(3, 3, "Unknown", "INTAKE");      //eevee, hasn't been checked yet
        addStartingAnimal(4, 4, "Injured", "INTAKE");      //growlithe, hurt so it'll take 2 visits
        view.showEvent("Shelter opens with " + shelter.getAnimals().size() + " Pokemon");
    }

    //little helper so we don't repeat the same "new Animal(...)"
    private void addStartingAnimal(int speciesIndex, int age, String health, String status) {
        Animal animal = new Animal(makeId(speciesIndex), SPECIES[speciesIndex], age, health, status);
        shelter.addAnimal(animal);
    }

    /** R1.2: a new animal may arrive from a random intake source. */
    private void handleIntake() {
        //roll 0-99, if it's 60 or higher nobody shows up today
        if (random.nextInt(100) >= ARRIVAL_CHANCE) {
            return;
        }

        //pick a random pokemon and age
        int speciesIndex = random.nextInt(SPECIES.length);
        int age = 1 + random.nextInt(MAX_AGE);   //+1 so we never get a 0 year old

        //most come in "Unknown" but sometimes they show up hurt
        String health = "Unknown";
        if (random.nextInt(100) < INJURED_CHANCE) {
            health = "Injured";
        }

        //how did it get here
        String source = INTAKE_SOURCES[random.nextInt(INTAKE_SOURCES.length)];

        //every new arrival starts in INTAKE until nurse joy looks at it
        Animal animal = new Animal(makeId(speciesIndex), SPECIES[speciesIndex], age, health, "INTAKE");
        shelter.addAnimal(animal);
        view.showEvent("Intake: " + describe(animal) + " arrived as " + source + " (" + health + ")");
    }

    /** R4.2 + Decorator: Nurse Joy treats every animal still in intake. */
    private void handleMedical() {
        for (Animal animal : shelter.getAnimals()) {
            //skip anyone who's already available or adopted
            if (!animal.getStatus().equals("INTAKE")) {
                continue;
            }

            //if they have no notes yet it's their first visit so they get the full workup
            //if they already have notes they're coming back from being injured, so just a checkup
            MedicalProcedure procedure;
            if (animal.getNotes().isEmpty()) {
                procedure = buildProcedure();    // first visit: exam plus random extras
            } else {
                procedure = new IntakeExam();    // follow-up visit: just the exam
            }
            nurseJoy.treat(animal, procedure);   //if they come out Healthy they become AVAILABLE

            //turn the notes list into something readable for the output
            String notes = "none";
            if (!animal.getNotes().isEmpty()) {
                notes = String.join(", ", animal.getNotes());
            }

            view.showEvent(nurseJoy.getName() + " examined " + animal.getId()
                    + ": health " + animal.getHealth()
                    + ", status " + animal.getStatus()
                    + ", notes [" + notes + "]");
        }
    }

    /** Randomly wraps the base exam with extra procedures at runtime. */
    //this is the decorator part, we start with a plain exam and keep wrapping it
    //so it could end up as like Dental(Microchip(Vaccine(Exam))) or just Exam by itself
    private MedicalProcedure buildProcedure() {
        MedicalProcedure procedure = new IntakeExam();   //everyone gets the basic exam
        if (random.nextInt(100) < DECORATOR_CHANCE) {
            procedure = new Vaccination(procedure);       //wrap it with a vaccine
        }
        if (random.nextInt(100) < DECORATOR_CHANCE) {
            procedure = new Microchipping(procedure);     //wrap it with a microchip
        }
        if (random.nextInt(100) < DECORATOR_CHANCE) {
            procedure = new DentalCleaning(procedure);    //wrap it with a teeth cleaning
        }
        return procedure;
    }

    /** R3.1 + R3.2 + Chain: an adopter with preferences is matched by Professor Oak. */
    private void handleAdoption() {
        //same idea as intake, roll to see if a trainer even comes in today
        if (random.nextInt(100) >= ADOPTER_CHANCE) {
            return;
        }

        //make up a random trainer and what they're looking for
        String trainer = TRAINERS[random.nextInt(TRAINERS.length)];
        String wanted = SPECIES[random.nextInt(SPECIES.length)];
        int minAge = 1 + random.nextInt(3);
        int maxAge = minAge + 2 + random.nextInt(4);   //always at least a couple years wider than min

        Adopter adopter = new Adopter(trainer, wanted, minAge, maxAge);
        shelter.addAdopter(adopter);
        view.showEvent("Adopter " + trainer + " wants " + wanted + ", aged " + minAge + "-" + maxAge);

        //go through every pokemon and let oak run it through the chain
        //first one that passes all the checks gets adopted and we stop looking
        for (Animal animal : shelter.getAnimals()) {
            if (professorOak.tryAdopt(adopter, animal)) {
                adoptions++;
                view.showEvent(professorOak.getName() + " matched " + trainer + " with "
                        + describe(animal) + ", now ADOPTED");
                return;
            }
        }

        //if we made it here nobody matched, which is the unsuccessful adoption outcome
        failedMatches++;
        view.showEvent(professorOak.getName() + " found no match for " + trainer);
    }

    //the final recap printed after the last day
    private void showSummary(int days) {
        int available = 0;
        int intake = 0;
        int adopted = 0;
        List<String> remaining = new ArrayList<>();   //everybody who didn't get adopted

        for (Animal animal : shelter.getAnimals()) {
            String status = animal.getStatus();

            //count up how many are in each status
            if (status.equals("AVAILABLE")) {
                available++;
            } else if (status.equals("INTAKE")) {
                intake++;
            } else {
                adopted++;
            }

            //keep track of who's still hanging out at the shelter
            if (!status.equals("ADOPTED")) {
                remaining.add(animal.getId() + " " + animal.getSpecies() + " (" + status + ")");
            }
        }

        view.showSummary("Days simulated: " + days);
        view.showSummary("Total Pokemon: " + shelter.getAnimals().size()
                + " | available " + available
                + " | intake " + intake
                + " | adopted " + adopted);
        view.showSummary("Successful adoptions: " + adoptions + " | no match: " + failedMatches);
        view.showSummary("Still at shelter: " + String.join(", ", remaining));
    }

    //makes ids like "#059-3", the dex number plus a counter so two arcanines never share an id
    private String makeId(int speciesIndex) {
        String id = String.format("#%03d-%d", DEX_NUMBERS[speciesIndex], nextId);
        nextId++;
        return id;
    }

    //quick way to print a pokemon like "#059-3 Arcanine (5y)"
    private String describe(Animal animal) {
        return animal.getId() + " " + animal.getSpecies() + " (" + animal.getAge() + "y)";
    }

    //getters so the tests can check what happened after a run
    public Shelter getShelter() {
        return shelter;
    }

    public int getAdoptions() {
        return adoptions;
    }

    public int getFailedMatches() {
        return failedMatches;
    }
}