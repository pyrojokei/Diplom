package ru.netology.data;

import com.github.javafaker.Faker;
import lombok.Value;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DataHelper {
    private static final Faker fakerEn = new Faker(new Locale("en"));
    private static final Faker fakerRu = new Faker(new Locale("ru"));

    private DataHelper() {
    }

    @Value
    public static class CardInfo {
        String cardNumber;
        String month;
        String year;
        String owner;
        String cvc;
    }

    // Базовые валидные данные
    public static String getApprovedCardNumber() {
        return "4444 4444 4444 4441";
    }

    public static String getDeclinedCardNumber() {
        return "4444 4444 4444 4442";
    }

    public static String getValidMonth() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("MM"));
    }

    public static String getValidYear() {
        return LocalDate.now().plusYears(2).format(DateTimeFormatter.ofPattern("yy"));
    }

    public static String getCurrentYear() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yy"));
    }

    public static String getValidOwner() {
        return fakerEn.name().firstName() + " " + fakerEn.name().lastName();
    }

    public static String getValidOwnerWithHyphen() {
        return "Anna-Maria Sidorova-Petrova";
    }

    public static String getValidCvc() {
        return fakerEn.numerify("###");
    }

    // Готовые наборы для позитивных сценариев
    public static CardInfo getApprovedCardInfo() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getDeclinedCardInfo() {
        return new CardInfo(getDeclinedCardNumber(), getValidMonth(), getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getApprovedCardWithHyphenOwner() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), getValidOwnerWithHyphen(), getValidCvc());
    }

    // Наборы для негативных сценариев: Номер карты
    public static CardInfo getEmptyCardNumber() {
        return new CardInfo("", getValidMonth(), getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getIncompleteCardNumber() {
        return new CardInfo("4444 4444 4444 444", getValidMonth(), getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getZeroCardNumber() {
        return new CardInfo("0000 0000 0000 0000", getValidMonth(), getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getNonExistentCardNumber() {
        return new CardInfo("4444 4444 4444 4443", getValidMonth(), getValidYear(), getValidOwner(), getValidCvc());
    }

    // Наборы для негативных сценариев: Месяц
    public static CardInfo getEmptyMonth() {
        return new CardInfo(getApprovedCardNumber(), "", getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getZeroMonth() {
        return new CardInfo(getApprovedCardNumber(), "00", getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getMonthGreaterThan12() {
        return new CardInfo(getApprovedCardNumber(), "13", getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getSingleDigitMonth() {
        return new CardInfo(getApprovedCardNumber(), "5", getValidYear(), getValidOwner(), getValidCvc());
    }

    public static CardInfo getExpiredMonthCurrentYear() {
        String pastMonth = LocalDate.now().minusMonths(1).format(DateTimeFormatter.ofPattern("MM"));
        return new CardInfo(getApprovedCardNumber(), pastMonth, getCurrentYear(), getValidOwner(), getValidCvc());
    }

    // Наборы для негативных сценариев: Год
    public static CardInfo getEmptyYear() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), "", getValidOwner(), getValidCvc());
    }

    public static CardInfo getPastYear() {
        String pastYear = LocalDate.now().minusYears(1).format(DateTimeFormatter.ofPattern("yy"));
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), pastYear, getValidOwner(), getValidCvc());
    }

    public static CardInfo getFutureYearBeyondLimit() {
        String farFutureYear = LocalDate.now().plusYears(7).format(DateTimeFormatter.ofPattern("yy"));
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), farFutureYear, getValidOwner(), getValidCvc());
    }

    // Наборы для негативных сценариев: Владелец
    public static CardInfo getEmptyOwner() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), "", getValidCvc());
    }

    public static CardInfo getCyrillicOwner() {
        String cyrillicName = fakerRu.name().firstName() + " " + fakerRu.name().lastName();
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), cyrillicName, getValidCvc());
    }

    public static CardInfo getNumericOwner() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), "Ivan123 Petrov456", getValidCvc());
    }

    public static CardInfo getSpecialCharsOwner() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), "Ivan!@# Petrov$%", getValidCvc());
    }

    public static CardInfo getSingleWordOwner() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), fakerEn.name().firstName(), getValidCvc());
    }

    // Наборы для негативных сценариев: CVC/CVV
    public static CardInfo getEmptyCvc() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), getValidOwner(), "");
    }

    public static CardInfo getTwoDigitCvc() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), getValidOwner(), fakerEn.numerify("##"));
    }

    public static CardInfo getZeroCvc() {
        return new CardInfo(getApprovedCardNumber(), getValidMonth(), getValidYear(), getValidOwner(), "000");
    }

    // Полностью пустая форма
    public static CardInfo getAllEmptyFields() {
        return new CardInfo("", "", "", "", "");
    }
}
