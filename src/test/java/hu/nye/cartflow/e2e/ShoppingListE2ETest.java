package hu.nye.cartflow.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShoppingListE2ETest {

    private static Playwright playwright;
    private static Browser browser;
    private static Page page;

    @BeforeAll
    static void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(true)
        );
        page = browser.newPage();
    }

    @AfterAll
    static void tearDown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    void shouldCompleteShoppingListWorkflow() {
        page.navigate("http://localhost:8080");

        // Regisztráció és automatikus bejelentkezés
        String username = "e2e_user_" + System.currentTimeMillis();
        String password = "test1234";

        page.locator("#authUser").fill(username);
        page.locator("#authPass").fill(password);
        page.locator("#registerBtn").click();

        page.locator("#newListName").waitFor();

        // Bevásárlólista létrehozása
        page.locator("#newListName").fill("Playwright tesztlista");
        page.locator("#createListBtn").click();

        page.locator("#itemName").waitFor();

        // Termék hozzáadása
        page.locator("#itemName").fill("Teszt tej");
        page.locator("#itemQty").fill("2");
        page.locator("#itemUnit").selectOption("liter");
        page.locator("#itemCategory").selectOption("Tejtermék");
        page.locator("#itemPrice").fill("450");
        page.locator("#addItemBtn").click();

        // A 900 Ft-os hátralévő összeg ellenőrzése
        page.waitForFunction(
                "() => document.querySelector('#remainingTotal').textContent.trim() === '900'"
        );

        assertEquals("900", page.locator("#remainingTotal").innerText().trim());
        assertTrue(page.locator("#itemsContainer").innerText().contains("Teszt tej"));

        // Termék kipipálása
        Locator checkbox = page.locator("#itemsContainer input[type=checkbox]").first();
        checkbox.check();

        // A hátralévő összegnek 0 Ft-ra kell változnia
        page.waitForFunction(
                "() => document.querySelector('#remainingTotal').textContent.trim() === '0'"
        );

        assertEquals("0", page.locator("#remainingTotal").innerText().trim());
    }
}
