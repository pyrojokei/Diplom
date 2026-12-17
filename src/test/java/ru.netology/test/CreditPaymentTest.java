package ru.netology.test;

import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.*;
import ru.netology.data.DataHelper;
import ru.netology.page.MainPage;
import ru.netology.page.PaymentPage;
import ru.netology.sql.SQLHelper;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CreditPaymentTest {
    private PaymentPage creditPage;

    @BeforeAll
    static void setUpAll() {
        SelenideLogger.addListener("allure", new AllureSelenide());
    }

    @AfterAll
    static void tearDownAll() {
        SelenideLogger.removeListener("allure");
    }

    @BeforeEach
    void setUp() {
        SQLHelper.cleanDatabase();
        open("http://localhost:8080");
        var mainPage = new MainPage();
        creditPage = mainPage.openCreditPayment();
    }

    @Test
    @DisplayName("TC-25. Покупка в кредит: успешное одобрение по карте APPROVED")
    void shouldApproveCreditPayment() {
        creditPage.fillAndSubmit(DataHelper.getApprovedCardInfo());
        creditPage.shouldShowSuccessNotification();
        assertEquals("APPROVED", SQLHelper.getCreditRequestStatus());
        assertEquals(1, SQLHelper.getCreditRequestCount());
        assertEquals(1, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-26. Покупка в кредит: отказ банка по карте DECLINED")
    void shouldDeclineCreditPayment() {
        creditPage.fillAndSubmit(DataHelper.getDeclinedCardInfo());
        creditPage.shouldShowErrorNotification();
        assertEquals("DECLINED", SQLHelper.getCreditRequestStatus());
        assertEquals(1, SQLHelper.getCreditRequestCount());
        assertEquals(1, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-27. Покупка в кредит: успешное одобрение с именем и фамилией через дефис")
    void shouldApproveCreditPaymentWithHyphenOwner() {
        creditPage.fillAndSubmit(DataHelper.getApprovedCardWithHyphenOwner());
        creditPage.shouldShowSuccessNotification();
        assertEquals("APPROVED", SQLHelper.getCreditRequestStatus());
        assertEquals(1, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-28. Покупка в кредит: пустое поле Номер карты")
    void shouldShowErrorIfCardNumberEmpty() {
        creditPage.fillAndSubmit(DataHelper.getEmptyCardNumber());
        creditPage.shouldShowCardNumberError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-29. Покупка в кредит: неполный номер карты (15 цифр)")
    void shouldShowErrorIfCardNumberIncomplete() {
        creditPage.fillAndSubmit(DataHelper.getIncompleteCardNumber());
        creditPage.shouldShowCardNumberError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-30. Покупка в кредит: номер карты из шестнадцати нулей")
    void shouldShowErrorIfCardNumberZeros() {
        creditPage.fillAndSubmit(DataHelper.getZeroCardNumber());
        creditPage.shouldShowCardNumberError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-31. Покупка в кредит: несуществующий номер карты")
    void shouldDeclineIfCardNumberNonExistent() {
        creditPage.fillAndSubmit(DataHelper.getNonExistentCardNumber());
        creditPage.shouldShowErrorNotification();
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-32. Покупка в кредит: пустое поле Месяц")
    void shouldShowErrorIfMonthEmpty() {
        creditPage.fillAndSubmit(DataHelper.getEmptyMonth());
        creditPage.shouldShowMonthError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-33. Покупка в кредит: значение месяца 00")
    void shouldShowErrorIfMonthZero() {
        creditPage.fillAndSubmit(DataHelper.getZeroMonth());
        creditPage.shouldShowMonthError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-34. Покупка в кредит: значение месяца 13")
    void shouldShowErrorIfMonthGreaterThan12() {
        creditPage.fillAndSubmit(DataHelper.getMonthGreaterThan12());
        creditPage.shouldShowMonthError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-35. Покупка в кредит: месяц из одной цифры (5)")
    void shouldShowErrorIfMonthSingleDigit() {
        creditPage.fillAndSubmit(DataHelper.getSingleDigitMonth());
        creditPage.shouldShowMonthError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-36. Покупка в кредит: истёкший месяц текущего года")
    void shouldShowErrorIfMonthExpired() {
        creditPage.fillAndSubmit(DataHelper.getExpiredMonthCurrentYear());
        creditPage.shouldShowMonthError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-37. Покупка в кредит: пустое поле Год")
    void shouldShowErrorIfYearEmpty() {
        creditPage.fillAndSubmit(DataHelper.getEmptyYear());
        creditPage.shouldShowYearError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-38. Покупка в кредит: прошедший год")
    void shouldShowErrorIfYearPast() {
        creditPage.fillAndSubmit(DataHelper.getPastYear());
        creditPage.shouldShowYearError("Истёк срок действия карты");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-39. Покупка в кредит: год превышающий допустимый срок действия")
    void shouldShowErrorIfYearBeyondLimit() {
        creditPage.fillAndSubmit(DataHelper.getFutureYearBeyondLimit());
        creditPage.shouldShowYearError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-40. Покупка в кредит: пустое поле Владелец")
    void shouldShowErrorIfOwnerEmpty() {
        creditPage.fillAndSubmit(DataHelper.getEmptyOwner());
        creditPage.shouldShowOwnerError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-41. Покупка в кредит: ввод кириллицы в поле Владелец")
    void shouldShowErrorIfOwnerCyrillic() {
        creditPage.fillAndSubmit(DataHelper.getCyrillicOwner());
        creditPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-42. Покупка в кредит: ввод цифр в поле Владелец")
    void shouldShowErrorIfOwnerNumeric() {
        creditPage.fillAndSubmit(DataHelper.getNumericOwner());
        creditPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-43. Покупка в кредит: ввод спецсимволов в поле Владелец")
    void shouldShowErrorIfOwnerSpecialChars() {
        creditPage.fillAndSubmit(DataHelper.getSpecialCharsOwner());
        creditPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-44. Покупка в кредит: ввод одного слова в поле Владелец")
    void shouldShowErrorIfOwnerSingleWord() {
        creditPage.fillAndSubmit(DataHelper.getSingleWordOwner());
        creditPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-45. Покупка в кредит: пустое поле CVC/CVV")
    void shouldShowErrorIfCvcEmpty() {
        creditPage.fillAndSubmit(DataHelper.getEmptyCvc());
        creditPage.shouldShowCvcError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-46. Покупка в кредит: неполный код CVC/CVV (2 цифры)")
    void shouldShowErrorIfCvcTwoDigits() {
        creditPage.fillAndSubmit(DataHelper.getTwoDigitCvc());
        creditPage.shouldShowCvcError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-47. Покупка в кредит: код CVC/CVV из трёх нулей (000)")
    void shouldShowErrorIfCvcZeros() {
        creditPage.fillAndSubmit(DataHelper.getZeroCvc());
        creditPage.shouldShowCvcError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-48. Покупка в кредит: отправка полностью пустой формы")
    void shouldShowErrorsIfAllFieldsEmpty() {
        creditPage.fillAndSubmit(DataHelper.getAllEmptyFields());
        creditPage.shouldShowCardNumberError("Неверный формат");
        creditPage.shouldShowMonthError("Неверный формат");
        creditPage.shouldShowYearError("Неверный формат");
        creditPage.shouldShowOwnerError("Поле обязательно для заполнения");
        creditPage.shouldShowCvcError("Неверный формат");
        assertEquals(0, SQLHelper.getCreditRequestCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }
}