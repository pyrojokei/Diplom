package ru.netology.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class MainPage {
    private final SelenideElement heading = $(byText("Путешествие дня"));
    private final SelenideElement buyButton = $$("button").findBy(exactText("Купить"));
    private final SelenideElement creditButton = $$("button").findBy(exactText("Купить в кредит"));

    public MainPage() {
        heading.shouldBe(visible);
    }

    public PaymentPage openCardPayment() {
        buyButton.click();
        return new PaymentPage("Оплата по карте");
    }

    public PaymentPage openCreditPayment() {
        creditButton.click();
        return new PaymentPage("Кредит по данным карты");
    }
}
