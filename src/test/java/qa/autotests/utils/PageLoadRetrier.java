package qa.autotests.utils;

import org.openqa.selenium.WebDriver;

/**
 * Повторная загрузка страницы, если википедия временно отвечает
 * страницей ошибки (http 429, слишком много запросов).
 */
public final class PageLoadRetrier {

    private static final String ERROR_TITLE_MARKER = "Wikimedia Error";

    private PageLoadRetrier() {
    }

    /** открыть url, при странице ошибки повторить */
    public static void openWithRetry(WebDriver driver, String url) {
        openWithRetry(driver, url, 6);
    }

    /** открыть url с числом попыток */
    public static void openWithRetry(WebDriver driver, String url, int attempts) {
        for (int attempt = 1; attempt <= attempts; attempt++) {
            driver.get(url);
            if (!isErrorPage(driver)) {
                return;
            }
            System.out.println("[PageLoadRetrier] Wikipedia вернул страницу ошибки (429), "
                    + "попытка " + attempt + " из " + attempts + ": " + url);
            sleepBeforeRetry();
        }
    }

    /** перезагрузить текущую страницу, если она - страница ошибки */
    public static void ensureLoaded(WebDriver driver) {
        for (int attempt = 1; attempt <= 5 && isErrorPage(driver); attempt++) {
            System.out.println("[PageLoadRetrier] Страница ошибки после перехода, "
                    + "повторная загрузка " + driver.getCurrentUrl());
            sleepBeforeRetry();
            driver.get(driver.getCurrentUrl());
        }
    }

    private static boolean isErrorPage(WebDriver driver) {
        String title = driver.getTitle();
        if (title != null && title.contains(ERROR_TITLE_MARKER)) {
            return true;
        }
        // у страницы 429 бывает и короткий заголовок "Error", проверяем текст
        String source = driver.getPageSource();
        return source != null && source.contains("Too many requests");
    }

    private static void sleepBeforeRetry() {
        try {
            Thread.sleep(8000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
