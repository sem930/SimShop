package model;

import model.SimSale;
import model.SimShopModel;
import model.Validators;

import java.util.List;

public class SimShopTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== ЗАПУСК ТЕСТОВ «САЛОН СВЯЗИ» ===\n");

        testValidatorsNegative();
        testControlStatistics();
        testAddAndDuplicate();

        System.out.println("\n=== ИТОГ: Пройдено = " + passed + ", Провалено = " + failed + " ===");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testValidatorsNegative() {
        System.out.println("--- 1. Негативные сценарии валидации ---");
        check("ФИО с цифрой (Анна1)", !Validators.isValidFullName("Анна1"));
        check("ФИО из одного слова (Анна)", !Validators.isValidFullName("Анна"));
        check("Серия паспорта < 4 цифр (451)", !Validators.isValidPassportSeries("451"));
        check("Номер паспорта < 6 цифр (12345)", !Validators.isValidPassportNumber("12345"));
        check("Код подразделения без дефиса (450001)", !Validators.isValidDepartmentCode("450001"));
        check("Телефон без +7 (89121234567)", !Validators.isValidPhone("89121234567"));
        check("Телефон короче 10 цифр (+7912123456)", !Validators.isValidPhone("+7912123456"));
        check("Дата неверного формата (2026-12-03)", !Validators.isValidDate("2026-12-03"));
        check("Несуществующая дата (32.12.2026)", !Validators.isValidDate("32.12.2026"));
    }

    private static void testControlStatistics() {
        System.out.println("\n--- 2. Контрольные значения статистики ---");
        SimShopModel model = new SimShopModel();

        // Без фильтров
        List<SimSale> all = model.filtered("Все", "");
        check("Без фильтров: записей = 12", all.size() == 12);
        check("Без фильтров: выручка = 9000", model.revenue(all) == 9000);
        check("Без фильтров: средний чек = 750.00", "750.00".equals(model.average(all)));
        check("Без фильтров: День = 4", model.countPeriod(all, "День") == 4);
        check("Без фильтров: Неделя = 8", model.countPeriod(all, "Неделя") == 8);
        check("Без фильтров: Месяц = 6", model.countPeriod(all, "Месяц") == 6);
        check("Без фильтров: Год = 11", model.countPeriod(all, "Год") == 11);
        check("Без фильтров: уникальных клиентов = 9", model.uniqueClients(all) == 9);
        check("Выручка по тарифу Безлим = 3600", model.revenueByTariff(all, "Безлим") == 3600);
        check("Топ-3 без фильтров", List.of("Безлим — 4", "Оптимум — 3", "Старт — 3").equals(model.top3(all)));

        // Тариф Безлим
        List<SimSale> bezlim = model.filtered("Безлим", "");
        check("Безлим: записей = 4", bezlim.size() == 4);
        check("Безлим: выручка = 3600", model.revenue(bezlim) == 3600);
        check("Безлим: средний = 900.00", "900.00".equals(model.average(bezlim)));

        // ФИО «анна»
        List<SimSale> anna = model.filtered("Все", "анна");
        check("ФИО «анна»: записей = 2", anna.size() == 2);
        check("ФИО «анна»: выручка = 2400", model.revenue(anna) == 2400);
        check("ФИО «анна»: средний = 1200.00", "1200.00".equals(model.average(anna)));
        check("ФИО «анна»: уникальных = 1", model.uniqueClients(anna) == 1);

        // Пустая выборка («яяяя»)
        List<SimSale> empty = model.filtered("Все", "яяяя");
        check("Пустая выборка: записей = 0", empty.isEmpty());
        check("Пустая выборка: выручка = 0", model.revenue(empty) == 0);
        check("Пустая выборка: средний = —", "—".equals(model.average(empty)));
        check("Пустая выборка: День = 0", model.countPeriod(empty, "День") == 0);
    }

    private static void testAddAndDuplicate() {
        System.out.println("\n--- 3. Добавление записи и проверка дубля ---");
        SimShopModel model = new SimShopModel();

        // Успешное добавление (Егор Орлов)
        String errOk = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум");
        check("Успешное добавление возвращает null", errOk == null);

        List<SimSale> afterAdd = model.filtered("Все", "");
        check("После добавления: записей = 13", afterAdd.size() == 13);
        check("После добавления: выручка = 9500", model.revenue(afterAdd) == 9500);
        check("После добавления: средний = 730.77", "730.77".equals(model.average(afterAdd)));

        // Дубль номера (+79121234567)
        String errDup = model.tryAdd("Тест Тестов", "4599", "999999", "450-099", "+79121234567", "03.12.2026", "Старт");
        check("Дубль номера отклоняется с упоминанием поля Телефон", errDup != null && errDup.contains("Телефон"));
        check("Журнал после дубля не изменился (13 записей)", model.filtered("Все", "").size() == 13);
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            System.out.println("[OK]   " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }
}