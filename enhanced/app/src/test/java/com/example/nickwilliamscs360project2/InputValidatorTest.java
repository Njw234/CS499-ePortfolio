package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.nickwilliamscs360project2.validation.InputValidator;
import com.example.nickwilliamscs360project2.validation.ValidationException;

import org.junit.Test;

public class InputValidatorTest {

    @Test
    public void itemName_isTrimmed() throws ValidationException {
        assertEquals("Widget", InputValidator.validateItemName("  Widget  "));
    }

    @Test
    public void itemName_blankIsRejected() {
        assertThrows(ValidationException.class, () -> InputValidator.validateItemName("   "));
        assertThrows(ValidationException.class, () -> InputValidator.validateItemName(null));
    }

    @Test
    public void itemName_tooLongIsRejected() {
        String longName = new String(new char[InputValidator.MAX_ITEM_NAME_LENGTH + 1]).replace('\0', 'a');
        assertThrows(ValidationException.class, () -> InputValidator.validateItemName(longName));
    }

    @Test
    public void itemName_injectionCharactersRejected() {
        assertThrows(ValidationException.class,
                () -> InputValidator.validateItemName("x'; DROP TABLE inventory;--"));
    }

    @Test
    public void quantity_parsesValidNumber() throws ValidationException {
        assertEquals(42, InputValidator.parseQuantity(" 42 "));
    }

    @Test
    public void quantity_rejectsNonNumericNegativeAndOverflow() {
        assertThrows(ValidationException.class, () -> InputValidator.parseQuantity("abc"));
        assertThrows(ValidationException.class, () -> InputValidator.parseQuantity("-1"));
        assertThrows(ValidationException.class, () -> InputValidator.parseQuantity("99999999999"));
        assertThrows(ValidationException.class, () -> InputValidator.parseQuantity(""));
    }

    @Test
    public void username_rules() throws ValidationException {
        assertEquals("nick_w", InputValidator.validateUsername(" nick_w "));
        assertThrows(ValidationException.class, () -> InputValidator.validateUsername("ab"));
        assertThrows(ValidationException.class, () -> InputValidator.validateUsername("bad name!"));
    }

    @Test
    public void newPassword_requiresLengthLetterAndDigit() throws ValidationException {
        assertEquals("secure123", InputValidator.validateNewPassword("secure123"));
        assertThrows(ValidationException.class, () -> InputValidator.validateNewPassword("short1"));
        assertThrows(ValidationException.class, () -> InputValidator.validateNewPassword("lettersonly"));
        assertThrows(ValidationException.class, () -> InputValidator.validateNewPassword("12345678"));
    }

    @Test
    public void role_mustBeKnown() throws ValidationException {
        assertEquals("Manager", InputValidator.validateRole("Manager"));
        assertThrows(ValidationException.class, () -> InputValidator.validateRole("Admin"));
    }
}
