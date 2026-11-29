import static org.junit.jupiter.api.Assertions.assertEquals;

import controller.SimulationController;
import model.Shelter;
import org.junit.jupiter.api.Test;
import view.ConsoleView;

//whole simulation tests
public class SimulationTest {

    @Test
    void startsWithFiveAnimals() {
        SimulationController sim = new SimulationController(new Shelter(), new ConsoleView(), 316L);
        sim.run(0);

        assertEquals(5, sim.getShelter().getAnimals().size());
    }

    @Test
    void sameSeedGivesSameResult() {
        SimulationController first = new SimulationController(new Shelter(), new ConsoleView(), 316L);
        SimulationController second = new SimulationController(new Shelter(), new ConsoleView(), 316L);
        first.run(7);
        second.run(7);

        assertEquals(first.getAdoptions(), second.getAdoptions());
    }
}