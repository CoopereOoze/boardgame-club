package com.example.boardgamesclient;

import com.example.boardgamesclient.util.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты проверки пользовательского ввода.
 */
class ValidatorTest {

    @Test
    void correctEmailsAreAccepted() {
        assertTrue(Validator.isEmail("user@club.ru"));
        assertTrue(Validator.isEmail("  ivan.petrov@mail.com "));
    }

    @Test
    void wrongEmailsAreRejected() {
        assertFalse(Validator.isEmail(null));
        assertFalse(Validator.isEmail(""));
        assertFalse(Validator.isEmail("user"));
        assertFalse(Validator.isEmail("user@club"));
        assertFalse(Validator.isEmail("us er@club.ru"));
    }

    @Test
    void timeIsParsed() {
        assertEquals(LocalTime.of(19, 30), Validator.parseTime("19:30"));
        assertEquals(LocalTime.of(9, 0), Validator.parseTime("9:00"));
    }

    @Test
    void wrongTimeReturnsNull() {
        assertNull(Validator.parseTime("25:00"));
        assertNull(Validator.parseTime("семь вечера"));
        assertNull(Validator.parseTime(""));
    }

    @Test
    void roleTitlesAreRussian() {
        assertEquals("Администратор", Validator.roleTitle("ADMIN"));
        assertEquals("Сотрудник клуба", Validator.roleTitle("MANAGER"));
        assertEquals("Посетитель", Validator.roleTitle("USER"));
    }
}
