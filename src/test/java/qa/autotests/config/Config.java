package qa.autotests.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Чтение настроек из config.properties.
 */
public final class Config {

    private static final Config INSTANCE = new Config();
    private final Properties props = new Properties();

    private Config() {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties не найден в classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать config.properties", e);
        }
    }

    /** значение по ключу, приоритет у системных свойств -D */
    public static String get(String key) {
        String sysValue = System.getProperty(key);
        if (sysValue != null && !sysValue.isEmpty()) {
            return sysValue;
        }
        return INSTANCE.props.getProperty(key);
    }

    /** значение с дефолтом, если ключа нет */
    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value == null || value.isEmpty() ? defaultValue : value;
    }

    /** базовый url сайта для веб-тестов */
    public static String baseUrl() {
        return get("web.baseUrl", "https://ru.wikipedia.org/");
    }

    public static boolean getBool(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
