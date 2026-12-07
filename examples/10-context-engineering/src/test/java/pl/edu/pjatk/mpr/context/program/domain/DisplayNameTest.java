package pl.edu.pjatk.mpr.context.program.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DisplayNameTest {
    @Test
    void rejects_null() {
        assertThrows(IllegalArgumentException.class, () -> DisplayName.of(null));
    }

    @Test
    void rejects_blank() {
        assertThrows(IllegalArgumentException.class, () -> DisplayName.of("   "));
    }

    @Test
    void trims_outer_whitespace() {
        assertEquals("Ada Nowak", DisplayName.of(" Ada Nowak ").value());
    }
}
