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

public class CardPaymentTest {
    private PaymentPage paymentPage;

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
        paymentPage = mainPage.openCardPayment();
    }

    @Test
    @DisplayName("TC-01. Оплата по карте: успешная покупка по карте APPROVED")
    void shouldApproveCardPayment() {
        paymentPage.fillAndSubmit(DataHelper.getApprovedCardInfo());
        paymentPage.shouldShowSuccessNotification();
        assertEquals("APPROVED", SQLHelper.getPaymentStatus());
        assertEquals(1, SQLHelper.getPaymentCount());
        assertEquals(1, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-02. Оплата по карте: отказ банка по карте DECLINED")
    void shouldDeclineCardPayment() {
        paymentPage.fillAndSubmit(DataHelper.getDeclinedCardInfo());
        paymentPage.shouldShowErrorNotification();
        assertEquals("DECLINED", SQLHelper.getPaymentStatus());
        assertEquals(1, SQLHelper.getPaymentCount());
        assertEquals(1, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-03. Оплата по карте: успешная покупка с именем и фамилией через дефис")
    void shouldApproveCardPaymentWithHyphenOwner() {
        paymentPage.fillAndSubmit(DataHelper.getApprovedCardWithHyphenOwner());
        paymentPage.shouldShowSuccessNotification();
        assertEquals("APPROVED", SQLHelper.getPaymentStatus());
        assertEquals(1, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-04. Оплата по карте: пустое поле Номер карты")
    void shouldShowErrorIfCardNumberEmpty() {
        paymentPage.fillAndSubmit(DataHelper.getEmptyCardNumber());
        paymentPage.shouldShowCardNumberError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-05. Оплата по карте: неполный номер карты (15 цифр)")
    void shouldShowErrorIfCardNumberIncomplete() {
        paymentPage.fillAndSubmit(DataHelper.getIncompleteCardNumber());
        paymentPage.shouldShowCardNumberError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-06. Оплата по карте: номер карты из шестнадцати нулей")
    void shouldShowErrorIfCardNumberZeros() {
        paymentPage.fillAndSubmit(DataHelper.getZeroCardNumber());
        paymentPage.shouldShowCardNumberError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-07. Оплата по карте: несуществующий номер карты")
    void shouldDeclineIfCardNumberNonExistent() {
        paymentPage.fillAndSubmit(DataHelper.getNonExistentCardNumber());
        paymentPage.shouldShowErrorNotification();
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-08. Оплата по карте: пустое поле Месяц")
    void shouldShowErrorIfMonthEmpty() {
        paymentPage.fillAndSubmit(DataHelper.getEmptyMonth());
        paymentPage.shouldShowMonthError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-09. Оплата по карте: значение месяца 00")
    void shouldShowErrorIfMonthZero() {
        paymentPage.fillAndSubmit(DataHelper.getZeroMonth());
        paymentPage.shouldShowMonthError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-10. Оплата по карте: значение месяца 13")
    void shouldShowErrorIfMonthGreaterThan12() {
        paymentPage.fillAndSubmit(DataHelper.getMonthGreaterThan12());
        paymentPage.shouldShowMonthError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-11. Оплата по карте: месяц из одной цифры (5)")
    void shouldShowErrorIfMonthSingleDigit() {
        paymentPage.fillAndSubmit(DataHelper.getSingleDigitMonth());
        paymentPage.shouldShowMonthError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-12. Оплата по карте: истёкший месяц текущего года")
    void shouldShowErrorIfMonthExpired() {
        paymentPage.fillAndSubmit(DataHelper.getExpiredMonthCurrentYear());
        paymentPage.shouldShowMonthError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-13. Оплата по карте: пустое поле Год")
    void shouldShowErrorIfYearEmpty() {
        paymentPage.fillAndSubmit(DataHelper.getEmptyYear());
        paymentPage.shouldShowYearError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-14. Оплата по карте: прошедший год")
    void shouldShowErrorIfYearPast() {
        paymentPage.fillAndSubmit(DataHelper.getPastYear());
        paymentPage.shouldShowYearError("Истёк срок действия карты");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-15. Оплата по карте: год превышающий допустимый срок действия")
    void shouldShowErrorIfYearBeyondLimit() {
        paymentPage.fillAndSubmit(DataHelper.getFutureYearBeyondLimit());
        paymentPage.shouldShowYearError("Неверно указан срок действия карты");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-16. Оплата по карте: пустое поле Владелец")
    void shouldShowErrorIfOwnerEmpty() {
        paymentPage.fillAndSubmit(DataHelper.getEmptyOwner());
        paymentPage.shouldShowOwnerError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-17. Оплата по карте: ввод кириллицы в поле Владелец")
    void shouldShowErrorIfOwnerCyrillic() {
        paymentPage.fillAndSubmit(DataHelper.getCyrillicOwner());
        paymentPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-18. Оплата по карте: ввод цифр в поле Владелец")
    void shouldShowErrorIfOwnerNumeric() {
        paymentPage.fillAndSubmit(DataHelper.getNumericOwner());
        paymentPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-19. Оплата по карте: ввод спецсимволов в поле Владелец")
    void shouldShowErrorIfOwnerSpecialChars() {
        paymentPage.fillAndSubmit(DataHelper.getSpecialCharsOwner());
        paymentPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-20. Оплата по карте: ввод одного слова в поле Владелец")
    void shouldShowErrorIfOwnerSingleWord() {
        paymentPage.fillAndSubmit(DataHelper.getSingleWordOwner());
        paymentPage.shouldShowOwnerError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-21. Оплата по карте: пустое поле CVC/CVV")
    void shouldShowErrorIfCvcEmpty() {
        paymentPage.fillAndSubmit(DataHelper.getEmptyCvc());
        paymentPage.shouldShowCvcError("Поле обязательно для заполнения");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-22. Оплата по карте: неполный код CVC/CVV (2 цифры)")
    void shouldShowErrorIfCvcTwoDigits() {
        paymentPage.fillAndSubmit(DataHelper.getTwoDigitCvc());
        paymentPage.shouldShowCvcError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-23. Оплата по карте: код CVC/CVV из трёх нулей (000)")
    void shouldShowErrorIfCvcZeros() {
        paymentPage.fillAndSubmit(DataHelper.getZeroCvc());
        paymentPage.shouldShowCvcError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }

    @Test
    @DisplayName("TC-24. Оплата по карте: отправка полностью пустой формы")
    void shouldShowErrorsIfAllFieldsEmpty() {
        paymentPage.fillAndSubmit(DataHelper.getAllEmptyFields());
        paymentPage.shouldShowCardNumberError("Неверный формат");
        paymentPage.shouldShowMonthError("Неверный формат");
        paymentPage.shouldShowYearError("Неверный формат");
        paymentPage.shouldShowOwnerError("Поле обязательно для заполнения");
        paymentPage.shouldShowCvcError("Неверный формат");
        assertEquals(0, SQLHelper.getPaymentCount());
        assertEquals(0, SQLHelper.getOrderCount());
    }
}