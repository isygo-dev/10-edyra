package eu.isygoit.service;

import eu.isygoit.enums.IEnumAdmissionStage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The pipeline rules shared by the server workflow and the screens: a prospect only moves forward, may skip stages,
 * and hands over to the enrollment once its application is filed.
 */
class AdmissionStageRulesTest {

    @Test
    void theProspectOwnsOnlyTheStagesBeforeTheFile() {
        assertEquals(List.of(IEnumAdmissionStage.Types.REQUEST, IEnumAdmissionStage.Types.VISIT,
                IEnumAdmissionStage.Types.APPLICATION), List.of(IEnumAdmissionStage.Types.values()));
        assertEquals(IEnumAdmissionStage.Types.APPLICATION, IEnumAdmissionStage.HANDOVER);
    }

    @Test
    void aProspectOnlyMovesForward() {
        for (IEnumAdmissionStage.Types from : IEnumAdmissionStage.Types.values()) {
            for (IEnumAdmissionStage.Types to : IEnumAdmissionStage.Types.values()) {
                assertEquals(to.ordinal() > from.ordinal(), IEnumAdmissionStage.canTransition(from, to),
                        from + " -> " + to);
            }
        }
    }

    @Test
    void stagesMaybeSkippedButNeverRepeated() {
        assertTrue(IEnumAdmissionStage.canTransition(IEnumAdmissionStage.Types.REQUEST,
                IEnumAdmissionStage.Types.APPLICATION));
        assertFalse(IEnumAdmissionStage.canTransition(IEnumAdmissionStage.Types.VISIT,
                IEnumAdmissionStage.Types.VISIT));
        assertFalse(IEnumAdmissionStage.canTransition(IEnumAdmissionStage.Types.APPLICATION,
                IEnumAdmissionStage.Types.REQUEST));
    }

    @Test
    void theLastStageHasNoWayForward() {
        assertEquals(List.of(), IEnumAdmissionStage.nextStages(IEnumAdmissionStage.Types.APPLICATION));
    }

    @Test
    void aProspectIsRegisteredInTheFirstStage() {
        assertEquals(List.of(IEnumAdmissionStage.INITIAL), IEnumAdmissionStage.nextStages(null));
        assertEquals(IEnumAdmissionStage.Types.REQUEST, IEnumAdmissionStage.INITIAL);
    }

    @Test
    void theIdentityOfTheChildIsRequiredFromTheApplicationOn() {
        assertFalse(IEnumAdmissionStage.requiresIdentity(null));
        assertFalse(IEnumAdmissionStage.requiresIdentity(IEnumAdmissionStage.Types.REQUEST));
        assertFalse(IEnumAdmissionStage.requiresIdentity(IEnumAdmissionStage.Types.VISIT));
        assertTrue(IEnumAdmissionStage.requiresIdentity(IEnumAdmissionStage.Types.APPLICATION));
    }

    @Test
    void conversionNeedsAFiledApplication() {
        assertFalse(IEnumAdmissionStage.canConvert(null));
        assertFalse(IEnumAdmissionStage.canConvert(IEnumAdmissionStage.Types.REQUEST));
        assertFalse(IEnumAdmissionStage.canConvert(IEnumAdmissionStage.Types.VISIT));
        assertTrue(IEnumAdmissionStage.canConvert(IEnumAdmissionStage.Types.APPLICATION));
    }

    @Test
    void theIdentityIsRequiredExactlyWhenTheProspectCanBeConverted() {
        for (IEnumAdmissionStage.Types stage : IEnumAdmissionStage.Types.values()) {
            assertEquals(IEnumAdmissionStage.canConvert(stage), IEnumAdmissionStage.requiresIdentity(stage), stage.name());
        }
    }
}
