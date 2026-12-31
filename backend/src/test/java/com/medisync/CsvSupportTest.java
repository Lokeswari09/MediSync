package com.medisync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CsvSupportTest {

    @Test
    void rendersNullCellsAsEmptyFields() {
        assertEquals("1,,PENDING,", CsvSupport.row(1, null, "PENDING", null));
    }

    @Test
    void quotesDelimitersAndEscapesFormulaPrefixes() {
        assertEquals("\"a,b\",'=SUM(A1)", CsvSupport.row("a,b", "=SUM(A1)"));
    }
}
