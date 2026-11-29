# SER316-Fall26-PetShelter

## Screen Cast Link: (I had to chop it up a lot.. I am sorry if it comes out weird at times..)
https://www.youtube.com/watch?v=MsTD5T-lP64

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

## JaCoCo Screenshot

![JaCoCO.png](JaCoCO.png)

This figure shows that I matched the requirement(60%) and exceeded it(96%). I believe when I went back fixed all the weirdness with my first
Astah diagram, I was able to eliminate most bugs and checking over with the first commit that was related to testing.

## Changes from Deliverable A Plan

- **Added MVC structure:** Controller with SimulationController which handles all the printing and the model which has all the logic really helped
with organization of the code in general. I went ahead and took out Shelter.runDay() because it goes with the controller.
- **The Vet sets the status to AVAILABLE:** One thing I noticed when I was working with the program was that everytime I did a healthy exam it would reject the animal.
to fix this issue I just made it to where the Healthy exam gives that marker for our animal to be available for adoption.
I would say this is the section where the two design pattern cross. On top of this, I added a path for Injury to Recovering to Healthy so that way our health check has something to go against.
- **Renamed AdoptionPeople to AdoptionCoordinator:** At the time, I was just going through not thinking about obvious names so I ended up just going with coordinator.
- **Decided to go with a pokemon theme:** Species, Pokedex ID's, Nurse Joy and Professor Oak, and a bunch of trainers. It felt more personal to me this way then just a regular animal shelter.

## Most Difficult Integration Issue

I was exporting the code from Astah not thinking about the labels I made with my human brain. When I exported it over to the pet shelter... I was taken a back because everything did not work.
If you see the commit history... It's embarrassing. I kept trying to fix every small thing and following the 82 error list. It took me a while just to fix all of that. There was incorrect syntax, 
wrong return methods, things where they shouldn't have been, it was a mess. Aside from that, in designing the project, was that handshake my patterns had to do. The decorator changed animal's status
but nothing was being updated to the actual status so the Chain was just rejecting every animal until that is I figured out to put the veterinarian in charge of changing an animal's state to healthy and available.

## What I Would Improve Next
- The first thing I would do is make a factory probably for animals/adopters for different Pokemon including type, ID, Region, etc. I think it would be a fun way to expand upon the project.
- Add a returned adoption outcome as well as a temperament handler for personality for the chain.

## Resources and AI Assistance
- Someone from our Slack recommended this and I really liked the clothing analogy this one used.https://refactoring.guru/design-patterns/decorator
"Use the Decorator pattern when you need to be able to assign extra behaviors to objects at runtime without breaking the code that uses these objects.
The Decorator lets you structure your business logic into layers, create a decorator for each layer and compose objects with various combinations of this logic at runtime.
The client code can treat all these objects in the same way, since they all follow a common interface."
- I pretty much used Claude for a basic rundown of our class material. In that, I wrote out a prompt detailing what I was trying to do if how my version of decorator and chain of responsibility worked together.
I kind of already knew how they worked because I read through a bit of the GoF book on design patterns, but having a quick example refresher on sequence diagrams really helped with the goal. The way it affected
my decision is like at the last moment I was trying to create some sort of elaborate method for every bit of the project but after talking about it with AI, I was able to realize that all I had to do was do it for the events because
when we tie the whole thing to the seed as in the assignment document, it just stays deterministic without extra steps. That being said, I had my five starting animals and the staff fixed with only random daily events.