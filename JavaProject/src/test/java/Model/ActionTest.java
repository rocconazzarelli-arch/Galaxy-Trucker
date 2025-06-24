package Model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ActionTest {

    @Test
    void testActionWithPenalty() {
        // Azione con penalità diretta (senza shootsMap)
        Action action = new Action("passenger", "days", 2, null);

        assertEquals("passenger", action.getTargetCondition());
        assertEquals("days", action.getPenaltyType());
        assertEquals(2, action.getPenaltyValue());
        assertNull(action.getShootsMap());
    }

    @Test
    void testActionWithShootsMap() {
        // Azione con shootsMap (senza penaltyType/penaltyValue)
        Pair shot1 = new Pair(1, 2); // small, up
        Pair shot2 = new Pair(2, 3); // big, right
        List<Pair> shots = List.of(shot1, shot2);

        Action action = new Action("drill", null, 0, shots);

        assertEquals("drill", action.getTargetCondition());
        assertNull(action.getPenaltyType());
        assertEquals(0, action.getPenaltyValue());
        assertNotNull(action.getShootsMap());
        assertEquals(2, action.getShootsMap().size());
        assertEquals(shot1, action.getShootsMap().get(0));
        assertEquals(shot2, action.getShootsMap().get(1));
    }

    @Test
    void getTargetCondition() {
    }

    @Test
    void getPenaltyType() {
    }

    @Test
    void getPenaltyValue() {
    }

    @Test
    void getShootsMap() {
    }
}