package dk.ek.stud.group8.delfinen.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US1 - Instantiér domæneklasser")
class MemberRegistryTest {
    private static final LocalDate VALID_DATE = LocalDate.of(2002, 5, 6);
    private static final LocalDate NOW = LocalDate.of(2026, 1, 1);
    private static final MembershipType PASSIVE = new MembershipType.Passive();

    @Nested
    @DisplayName("Gyldig")
    class valid {

        @Test
        @DisplayName("Registrering tilføjer medlemmet til samlingen")
        void addMemberAddsMembers() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random(42));
            var type = new MembershipType.Active(new ActivityType.Recreational());

            // Act
            Member member = registry.register(NOW, NOW, "Flemming", VALID_DATE, type);
            var found = registry.findMemberById(member.getMemberId());

            // Assert
            assertEquals(1, registry.getMembers().size());
            assertNotNull(found);
            assertEquals(member, found);
        }
    }
}