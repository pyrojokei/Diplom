package ru.netology.page;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import ru.netology.data.DataHelper;

import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class PaymentPage {
    private final ElementsCollection inputs = $$(".input__control");
    private final ElementsCollection inputContainers = $$(".input");

    private final SelenideElement cardNumberField = inputs.get(0);
    private final SelenideElement monthField = inputs.get(1);
    private final SelenideElement yearField = inputs.get(2);
    private final SelenideElement ownerField = inputs.get(3);
    private final SelenideElement cvcField = inputs.get(4);

    private final SelenideElement cardNumberError = inputContainers.get(0).$(".input__sub");
    private final SelenideElement monthError = inputContainers.get(1).$(".input__sub");
    private final SelenideElement yearError = inputContainers.get(2).$(".input__sub");
    private final SelenideElement ownerError = inputContainers.get(3).$(".input__sub");
    private final SelenideElement cvcError = inputContainers.get(4).$(".input__sub");

    private final SelenideElement continueButton = $$("button").findBy(exactText("Продолжить"));

    private final SelenideElement successNotification = $(".notification_status_ok");
    private final SelenideElement errorNotification = $(".notification_status_error");

    public PaymentPage(String expectedTitle) {
        $$("h3").findBy(exactText(expectedTitle)).shouldBe(visible);
    }

    public void fillAndSubmit(DataHelper.CardInfo card) {
        cardNumberField.setValue(card.getCardNumber());
        monthField.setValue(card.getMonth());
        yearField.setValue(card.getYear());
        ownerField.setValue(card.getOwner());
        cvcField.setValue(card.getCvc());
        continueButton.click();
    }

    public void shouldShowSuccessNotification() {
        successNotification.shouldBe(visible, Duration.ofSeconds(15))
                .shouldHave(text("Операция одобрена Банком"));
    }

    public void shouldShowErrorNotification() {
        errorNotification.shouldBe(visible, Duration.ofSeconds(15))
                .shouldHave(text("Ошибка! Банк отказал в проведении операции"));
    }

    public void shouldShowCardNumberError(String expectedText) {
        cardNumberError.shouldBe(visible).shouldHave(exactText(expectedText));
    }

    public void shouldShowMonthError(String expectedText) {
        monthError.shouldBe(visible).shouldHave(exactText(expectedText));
    }

    public void shouldShowYearError(String expectedText) {
        yearError.shouldBe(visible).shouldHave(exactText(expectedText));
    }

    public void shouldShowOwnerError(String expectedText) {
        ownerError.shouldBe(visible).shouldHave(exactText(expectedText));
    }

    public void shouldShowCvcError(String expectedText) {
        cvcError.shouldBe(visible).shouldHave(exactText(expectedText));
    }
}
