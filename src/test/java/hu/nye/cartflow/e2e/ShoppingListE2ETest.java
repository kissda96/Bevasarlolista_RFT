package hu.nye.cartflow.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void shouldCompleteShoppingListWorkflowIncludingRegistrationAndDeletion() {
        String username = "e2e_user_" + System.currentTimeMillis();
        String password = "test1234";
        String secondUsername = username + "_other";

        // Regisztráció külön oldalon, automatikus bejelentkezés nélkül.
        page.navigate("http://localhost:8080/register.html");
        page.locator("#registerUser").fill(username);
        page.locator("#registerPass").fill(password);
        page.locator("#registerBtn").click();
        page.locator("#alertBox.alert-success").waitFor();
        assertTrue(page.locator("#alertBox").innerText().contains("Sikeres regisztráció"));

        // A regisztráció után a felhasználó a bejelentkezési oldalra kerül.
        page.navigate("http://localhost:8080/");
        page.locator("#authUser").fill(username);
        page.locator("#authPass").fill(password);
        page.locator("#loginBtn").click();
        page.locator("#newListName").waitFor();

        // Bevásárlólista létrehozása.
        page.locator("#newListName").fill("Playwright tesztlista");
        page.locator("#createListBtn").click();
        page.locator("#itemName").waitFor();

        // Termék hozzáadása.
        page.locator("#itemName").fill("Teszt tej");
        page.locator("#itemQty").fill("2");
        page.locator("#itemUnit").selectOption("liter");
        page.locator("#itemCategory").selectOption("Tejtermék");
        page.locator("#itemPrice").fill("450");
        page.locator("#addItemBtn").click();

        // A 900 Ft-os hátralévő összeg ellenőrzése.
        page.waitForFunction(
                "() => document.querySelector('#remainingTotal').textContent.trim() === '900'"
        );
        assertEquals("900", page.locator("#remainingTotal").innerText().trim());
        assertTrue(page.locator("#itemsContainer").innerText().contains("Teszt tej"));

        // Termék megvásároltként jelölése.
        page.locator("#itemsContainer input[type=checkbox]").first().check();
        page.waitForFunction(
                "() => document.querySelector('#remainingTotal').textContent.trim() === '0'"
        );
        assertEquals("0", page.locator("#remainingTotal").innerText().trim());

        // Másik felhasználó létrehozása a törlési jogosultság ellenőrzéséhez.
        // A tesztadatok generált felhasználónevet és egyszerű tesztjelszót használnak.
        String registerSecondUserScript =
                "() => fetch('/api/auth/register', {" +
                        "method: 'POST'," +
                        "headers: { 'Content-Type': 'application/json' }," +
                        "body: JSON.stringify({ username: '" + secondUsername +
                        "', password: '" + password + "' })" +
                        "}).then(response => response.status)";
        Object registrationStatus = page.evaluate(registerSecondUserScript);
        assertEquals(201, ((Number) registrationStatus).intValue(),
                "A második tesztfelhasználó regisztrációjának sikerülnie kell.");

        // Másik felhasználó nem törölheti a lista tulajdonosának listáját.
        long listId = ((Number) page.evaluate("() => activeListId")).longValue();
        String secondUserBasicAuth = Base64.getEncoder().encodeToString(
                (secondUsername + ":" + password).getBytes(StandardCharsets.UTF_8)
        );
        String forbiddenDeleteScript =
                "() => fetch('/api/lists/" + listId + "', {" +
                        "method: 'DELETE'," +
                        "headers: { 'Authorization': 'Basic " + secondUserBasicAuth + "' }" +
                        "}).then(response => response.status)";
        Object deleteStatus = page.evaluate(forbiddenDeleteScript);
        assertEquals(403, ((Number) deleteStatus).intValue(),
                "A másik felhasználó nem törölheti az idegen listát.");

        // A lista tulajdonosa törölheti a listát; a megerősítő ablakot elfogadjuk.
        page.onDialog(Dialog::accept);
        page.locator("button[aria-label='Playwright tesztlista lista törlése']").click();
        page.waitForFunction(
                "() => document.querySelectorAll('#listsContainer button[aria-label]').length === 0"
        );
        assertFalse(page.locator("#listsContainer").innerText().contains("Playwright tesztlista"));
        assertTrue(page.locator("#noListSelected").isVisible());
    }
}