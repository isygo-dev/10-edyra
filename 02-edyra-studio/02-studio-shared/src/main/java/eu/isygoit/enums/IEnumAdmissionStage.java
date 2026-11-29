package eu.isygoit.enums;

import java.util.Arrays;
import java.util.List;

/**
 * Pipeline stages of a prospect: the <em>before-the-file</em> part of the admission. A prospect only moves forward,
 * and may skip stages (a family that applies without visiting); a mistake is corrected by marking the prospect as lost
 * and registering it again.
 *
 * <pre>
 * REQUEST -> VISIT -> APPLICATION  ==> converted: the student and the enrollment are created
 * </pre>
 *
 * <p><b>Boundary with the enrollment.</b> The prospect owns what happens until the family files its application. From
 * then on the {@link IEnumEnrollmentStatus enrollment} owns everything else (review, offer, reserved seat, deposit,
 * confirmation, attendance, exit): the conversion creates the enrollment in its {@code APPLICATION} status, which is
 * exactly where the family stands, and the payments live on the enrollment only. The student status
 * {@code PROSPECT} of {@link IEnumStudentStatus} is another thing: a student record that is not admitted yet.
 */
public interface IEnumAdmissionStage {

    int STR_ENUM_SIZE = 20;

    /**
     * The stage every prospect is created in.
     */
    Types INITIAL = Types.REQUEST;

    /**
     * The stage from which the child must be identified (gender, date of birth) and the prospect can be converted:
     * the application is filed, the student record and the enrollment are built from the prospect.
     */
    Types HANDOVER = Types.APPLICATION;

    /**
     * The stages a prospect in {@code current} may move to: every later stage.
     */
    static List<Types> nextStages(Types current) {
        if (current == null) {
            return List.of(INITIAL);
        }
        return Arrays.stream(Types.values()).filter(stage -> stage.ordinal() > current.ordinal()).toList();
    }

    static boolean canTransition(Types from, Types to) {
        return to != null && nextStages(from).contains(to);
    }

    /**
     * A prospect can be converted once its application is filed.
     */
    static boolean canConvert(Types current) {
        return current != null && current.ordinal() >= HANDOVER.ordinal();
    }

    /**
     * From the application on, the school needs the gender and the date of birth of the child: the student record
     * and the enrollment are built from them.
     */
    static boolean requiresIdentity(Types stage) {
        return stage != null && stage.ordinal() >= HANDOVER.ordinal();
    }

    enum Types implements IEnum {
        REQUEST("REQUEST"),
        VISIT("VISIT"),
        APPLICATION("APPLICATION");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        @Override
        public String meaning() {
            return meaning;
        }
    }
}
