package eu.isygoit.service;

import eu.isygoit.dto.data.AdmissionGroupLineErrorDto;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.util.AdmissionGroupMemberLines;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Rules of the groups of prospects shared by the server and the screens: which statuses a user may set, and how the
 * bulk entry of members is read.
 */
class AdmissionGroupRulesTest {

    private static List<String> causes(AdmissionGroupMemberLines.Parsed parsed) {
        return parsed.errors().stream().map(error -> error.getLine() + ":" + error.getCause()).toList();
    }

    @Test
    void onlyTheManualStatusesAreSetByHand() {
        assertEquals(List.of(IEnumGroupStatus.Types.NEW, IEnumGroupStatus.Types.ACTIVE,
                IEnumGroupStatus.Types.CONFIRMED), IEnumGroupStatus.MANUAL);
        assertTrue(IEnumGroupStatus.isClosed(IEnumGroupStatus.Types.CANCELLED));
        assertTrue(IEnumGroupStatus.isClosed(IEnumGroupStatus.Types.LOST));
        assertFalse(IEnumGroupStatus.isClosed(IEnumGroupStatus.Types.CONFIRMED));
        assertFalse(IEnumGroupStatus.isClosed(null));
        for (IEnumGroupStatus.Types status : IEnumGroupStatus.Types.values()) {
            assertTrue(IEnumGroupStatus.MANUAL.contains(status) != IEnumGroupStatus.isClosed(status),
                    status + " is either manual or closing");
        }
    }

    @Test
    void aLineIsReadWithSemicolonTabOrComma() {
        var parsed = AdmissionGroupMemberLines.parse("Martin;Lea;lea@example.com;0600\nDurand\tPaul\nBenali,Sara,,0611");
        assertEquals(List.of(), parsed.errors());
        assertEquals(3, parsed.lines().size());
        assertEquals("Martin", parsed.lines().get(0).getLastName());
        assertEquals("lea@example.com", parsed.lines().get(0).getContactEmail());
        assertNull(parsed.lines().get(1).getContactEmail());
        assertNull(parsed.lines().get(2).getContactEmail());
        assertEquals("0611", parsed.lines().get(2).getContactPhone());
    }

    @Test
    void blankLinesAreSkippedButKeepTheirNumbers() {
        var parsed = AdmissionGroupMemberLines.parse("Martin;Lea\n\n  \nDurand");
        assertEquals(1, parsed.lines().size());
        assertEquals(List.of("4:columns"), causes(parsed));
    }

    @Test
    void anUnusableLineIsReportedAndTheOthersKept() {
        var parsed = AdmissionGroupMemberLines.parse(
                "Martin;Lea\n;Paul\nDurand;Paul;not-an-email\nBenali;Sara;a@b.co;0611;extra\nGood;Name");
        assertEquals(2, parsed.lines().size());
        assertEquals(List.of("2:name", "3:email", "4:columns"), causes(parsed));
    }

    @Test
    void moreThanTheLimitIsRefusedFromTheFirstExcessLineOn() {
        String text = IntStream.rangeClosed(1, AdmissionGroupMemberLines.MAX_LINES + 5)
                .mapToObj(i -> "Name" + i + ";First" + i).collect(Collectors.joining("\n"));
        var parsed = AdmissionGroupMemberLines.parse(text);
        assertEquals(AdmissionGroupMemberLines.MAX_LINES, parsed.lines().size());
        assertEquals(List.of((AdmissionGroupMemberLines.MAX_LINES + 1) + ":limit"), causes(parsed));
    }

    @Test
    void nothingToReadGivesNothing() {
        assertTrue(AdmissionGroupMemberLines.parse(null).lines().isEmpty());
        assertTrue(AdmissionGroupMemberLines.parse("  \n ").lines().isEmpty());
        List<AdmissionGroupLineErrorDto> none = AdmissionGroupMemberLines.parse("").errors();
        assertTrue(none.isEmpty());
    }
}
