# SER316-Fall26-PetShelter
This is an X-day (≥7-day) simulation for a pet shelter.

**Mandatory simulation behavior**
These requirements do not count toward the six selected subrequirements:
1. Run automatically for at least seven cycles, where a cycle may represent one day.
2. Accept –days and –seed command-line arguments. The same day count and seed
   must produce the same simulation result.
3. Produce consistent CYCLE, EVENT, and SUMMARY output (println) showing time progression, important state changes, and final state.
4. Include more than static sample data: objects must be created or updated and
   interact as the simulation progresses.

** Grouping choices **
R1. Animals and intake
    - R1.1  Start with at least five animals and track an ID, species, age, and health status	
    - R1.2 Allow new animals to arrive during the simulation through at least one intake source
such as stray, surrender, or transfer.

R2. People and assignments
    - R2.1 Define at least two staff roles with different responsibilities
R3. Adoption and matching
    - R3.1 Represent adopter preferences using at least two characteristics such as species, size,
age range, or temperament.
    - R3.2  Match an adopter to an eligible animal and update the relevant adoption state.
R4. Care and medical events
    - R4.2 Schedule and perform a medical action such as an intake exam, treatment, or vaccination.

**Design Pattern Choice (≥2 design patterns)**

1. **Chain of Responsibility**
    **Design Problem:** Deciding on whether an animal matches a potential adopter. Assuming from the prompt, there are different
attributes people look for in a new fur-friend. Creating a giant if/else or switch statement would be easy to keep adding but hard to maintain.
    **Solution:** Each rule becomes its own handler. A match request goes through a chain until it reaches the end or a handler rejects it.
2. **Decorator**
   **Design Problem:** New arrivals need different medical procedures(Vaccinations, MicroChips, DentalCleaning). A subclass for every procedure would quickly jump up complexity.
   **Proposed Solutio:** One base procedure wrapped at runtime with decorators with each decorator detailing one procedure.

**The Vision!**
1. Intake: A new animal arrives (R1.2)
2. Veterinarian comes into  play (R4.2,R2.1) (Decorator)
3. Adoption Agency (R2.1) runs the adopter and animal through the match chain(R3.1,3.2) (Chain of Responsibility)
4. Print out the adoption event + summary noting of the changes and things that happen in a day.

Below decorator pattern is on the bottom left and the CoR pattern is the bottom right.
![PetShelter.png](PetShelter.png)

# Final Design Report
## Requirement Traceability
| Req | Implementation classes | Pattern contribution | Tests | Simulation evidence (`-days 7 -seed 316`) |
|---|---|---|---|---|
| R1.1 Starting animals | `SimulationController.setupStartingAnimals()`, `Animal` | None (setup) | `SimulationTest.startsWithFiveAnimals` | `EVENT Shelter opens with 5 Pokemon` |
| R1.2 New arrivals | `SimulationController.handleIntake()`, `Animal` | Creates INTAKE animals that feed the Decorator step | `SimulationTest.sameSeedGivesSameResult` | `EVENT Intake: #058-6 Growlithe (5y) arrived as TRANSFER (Unknown)` |
| R2.1 Two staff roles | `Staff`, `Veterinarian`, `AdoptionCoordinator` | Veterinarian is the Decorator client, AdoptionCoordinator is the Chain client | `IntegrationTest.vetThenAdoptionWorks` | `Nurse Joy examined ...` / `Professor Oak matched ...` |
| R3.1 Adopter preferences | `Adopter`, `SpeciesCheck`, `AgeRangeCheck` | Chain handlers read the preferences | `ChainTest.wrongSpeciesIsRejected`, `rightSpeciesIsAccepted`, `tooOldIsRejected` | `EVENT Adopter Ash wants Pidgey, aged 3-5` |
| R3.2 Match + update state | `AdoptionCoordinator.tryAdopt()`, `AvailabilityCheck`, `Animal.setStatus()` | Chain decides, coordinator updates status to ADOPTED | `IntegrationTest.vetThenAdoptionWorks`, `cannotAdoptBeforeVetVisit` | `EVENT Professor Oak matched Misty with #059-3 Arcanine (5y), now ADOPTED` |
| R4.2 Medical action | `IntakeExam`, `Vaccination`, `Microchipping`, `DentalCleaning`, `Veterinarian` | Decorator wraps the exam at runtime | `DecoratorTest.examMakesAnimalHealthy`, `vaccinationAddsANote` | `EVENT Nurse Joy examined #133-4: health Healthy, status AVAILABLE, notes [Vaccinated, Microchipped, Teeth cleaned]` |

## Pattern Roles

## Decorator (medical procedures)
| Pattern role | Class |
|---|---|
| Component | `MedicalProcedure` (interface) |
| Concrete Component | `IntakeExam` |
| Decorator | `ProcedureDecorator` (abstract, holds `wrapped`) |
| Concrete Decorators | `Vaccination`, `Microchipping`, `DentalCleaning` |
| Client | `Veterinarian` (procedure built in `SimulationController.buildProcedure()`) |

## Chain of Responsibility (adoption matching)
| Pattern role | Class |
|---|---|
| Handler | `MatchHandler` (abstract, holds `next`) |
| Concrete Handlers | `SpeciesCheck`, `AgeRangeCheck`, `HealthCheck`, `AvailabilityCheck` |
| Client | `AdoptionCoordinator` (chain built once in `SimulationController.buildMatchChain()`) |

## Why Each Pattern?
**Chain of Responsibility:** Matching everything together has many rules like the species, age, health, availability. As said before,
instead of one long if/esle or switch statement, every rule has its own ability to approve/deny and pass it on to the next handler.
If we want to add temperament for example, we would simply add one more handler class. Bonus is that it helps with readability because everything
is organized in seperate files.

**Decorator:** New arrivals all need different combinations regardless if healthy or not. If we created subclasses for each procedure like for exams, vaccines, microchipping, etc.
would create a mess of functions to display what we need. With the decorator pattern, our base exam gets wrapped up at runtime, and the randoms created in the controller
decides which of th wrappers will be a part of each animal. This means that every animal gets different procedures done while the output stays "deterministic".

## Sequence Diagram detailing the whole idea
![Sequence Diagram0.jpg](Sequence%20Diagram0.jpg)