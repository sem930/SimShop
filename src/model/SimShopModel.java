package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SimShopModel {
    private static final LocalDate STUDY_DATE = LocalDate.of(2026, 12, 3);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Map<String, Integer> PRICES = Map.of(
            "Старт", 300,
            "Оптимум", 500,
            "Безлим", 900,
            "Премиум", 1500
    );

    private final List<SimSale> stubData = new ArrayList<>();

    public SimShopModel() {
        stubData.add(new SimSale(LocalDate.of(2026, 12, 3), "Анна Смирнова", "4512", "123456", "450-001", "+79121234567", "Безлим", 900));
        stubData.add(new SimSale(LocalDate.of(2026, 12, 3), "Иван Петров", "4512", "234567", "450-002", "+79121234568", "Старт", 300));
        stubData.add(new SimSale(LocalDate.of(2026, 12, 3), "Ольга Иванова", "4513", "345678", "450-003", "+79031112233", "Оптимум", 500));
        stubData.add(new SimSale(LocalDate.of(2026, 12, 1), "Пётр Соколов", "4513", "456789", "450-004", "+79031112234", "Премиум", 1500));
        stubData.add(new SimSale(LocalDate.of(2026, 11, 28), "Мария Лебедева", "4514", "567890", "450-005", "+79129998877", "Безлим", 900));
        stubData.add(new SimSale(LocalDate.of(2026, 11, 27), "Дмитрий Ким", "4514", "678901", "450-006", "+79035556677", "Старт", 300));
        stubData.add(new SimSale(LocalDate.of(2026, 11, 20), "Сергей Волков", "4515", "789012", "450-007", "+79261112233", "Оптимум", 500));
        stubData.add(new SimSale(LocalDate.of(2026, 10, 15), "Елена Морозова", "4515", "890123", "450-008", "+79261112234", "Безлим", 900));
        stubData.add(new SimSale(LocalDate.of(2026, 3, 5), "Анна Смирнова", "4512", "123456", "450-001", "+79121234569", "Премиум", 1500));
        stubData.add(new SimSale(LocalDate.of(2025, 12, 12), "Иван Петров", "4512", "234567", "450-002", "+79121234570", "Старт", 300));
        stubData.add(new SimSale(LocalDate.of(2026, 12, 2), "Артём Новиков", "4516", "901234", "450-009", "+79811112233", "Оптимум", 500));
        stubData.add(new SimSale(LocalDate.of(2026, 12, 3), "Артём Новиков", "4516", "901234", "450-009", "+79811112234", "Безлим", 900));
    }

    public List<SimSale> filtered(String tariff, String nameQuery) {
        String query = nameQuery == null ? "" : nameQuery.trim().toLowerCase(Locale.ROOT);
        List<SimSale> result = new ArrayList<>();
        for (SimSale s : stubData) {
            boolean tariffMatch = tariff == null || tariff.equals("Все") || s.tariff().equals(tariff);
            boolean nameMatch = query.isEmpty() || s.fullName().toLowerCase(Locale.ROOT).contains(query);
            if (tariffMatch && nameMatch) {
                result.add(s);
            }
        }
        return result;
    }

    public String tryAdd(String fullName, String series, String number, String code, String phone, String dateText, String tariff) {
        if (!Validators.isValidFullName(fullName)) {
            return "Ошибка: поле «ФИО» заполнено неверно";
        }
        if (!Validators.isValidPassportSeries(series)) {
            return "Ошибка: поле «Серия паспорта» должно содержать 4 цифры";
        }
        if (!Validators.isValidPassportNumber(number)) {
            return "Ошибка: поле «Номер паспорта» должно содержать 6 цифр";
        }
        if (!Validators.isValidDepartmentCode(code)) {
            return "Ошибка: поле «Код подразделения» должно быть в формате 000-000";
        }
        if (!Validators.isValidPhone(phone)) {
            return "Ошибка: поле «Телефон» должно начинаться с +7 и содержать 10 цифр";
        }
        if (!Validators.isValidDate(dateText)) {
            return "Ошибка: поле «Дата» неверного формата или не существует";
        }
        if (tariff == null || !PRICES.containsKey(tariff)) {
            return "Ошибка: поле «Тариф» не выбрано";
        }

        String cleanPhone = phone.trim();
        for (SimSale s : stubData) {
            if (s.phone().equals(cleanPhone)) {
                return


                        "Ошибка: поле «Телефон» — номер уже зарегистрирован";
            }
        }

        LocalDate date = LocalDate.parse(dateText.trim(), FORMATTER);
        int price = PRICES.get(tariff);
        stubData.add(new SimSale(
                date,
                fullName.trim().replaceAll("\\s+", " "),
                series.trim(),
                number.trim(),
                code.trim(),
                cleanPhone,
                tariff,
                price
        ));
        return null;
    }

    public int countPeriod(List<SimSale> list, String period) {
        if (list == null || list.isEmpty() || period == null) {
            return 0;
        }
        LocalDate weekStart = STUDY_DATE.minusDays(6); // 27.11.2026
        int count = 0;
        for (SimSale s : list) {
            LocalDate d = s.date();
            boolean match = switch (period) {
                case "День" -> d.equals(STUDY_DATE);
                case "Неделя" -> !d.isBefore(weekStart) && !d.isAfter(STUDY_DATE);
                case "Месяц" -> d.getYear() == STUDY_DATE.getYear() && d.getMonth() == STUDY_DATE.getMonth();
                case "Год" -> d.getYear() == STUDY_DATE.getYear();
                default -> false;
            };
            if (match) {
                count++;
            }
        }
        return count;
    }

    public int revenue(List<SimSale> list) {
        if (list == null) {
            return 0;
        }
        int sum = 0;
        for (SimSale s : list) {
            sum += s.price();
        }
        return sum;
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return "—";
        }
        return String.format(Locale.US, "%.2f", (double) revenue(list) / list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (list == null || tariff == null) {
            return 0;
        }
        int sum = 0;
        for (SimSale s : list) {
            if (s.tariff().equals(tariff)) {
                sum += s.price();
            }
        }
        return sum;
    }

    public List<String> top3(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        Map<String, Integer> counts = new HashMap<>();
        for (SimSale s : list) {
            counts.merge(s.tariff(), 1, Integer::sum);
        }
        return counts.entrySet().stream()
                .sorted((a, b) -> {
                    int cmp = Integer.compare(b.getValue(), a.getValue());
                    return cmp != 0 ? cmp : a.getKey().compareTo(b.getKey());
                })
                .limit(3)
                .map(e -> e.getKey() + " — " + e.getValue())
                .toList();
    }

    public int uniqueClients(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        Set<String> clients = new HashSet<>();
        for (SimSale s : list) {
            clients.add(s.passportSeries() + ":" + s.passportNumber());
        }
        return clients.size();
    }
}