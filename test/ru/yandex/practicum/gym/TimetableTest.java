package ru.yandex.practicum.gym;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.*;

public class TimetableTest {

    // ТЕСТ 1.
    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Измайлов", "К.", "В."); // Понедельник — Измайлов К.В.
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        // Проверить, что за понедельник вернулось одно занятие
        TreeMap<TimeOfDay, List<TrainingSession>> suspect = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        assertNotNull(suspect);
        assertEquals(1, suspect.size());

        // Проверить, что за вторник не вернулось занятий
        suspect = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        assertNotNull(suspect);
        assertTrue(suspect.isEmpty());
    }

    // ТЕСТ 2.
    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach izmailov = new Coach("Измайлов", "К.", "В."); // Измайлов К.В. — пн, ср, сб
        Coach semenov = new Coach("Семёнов", "В.", "К."); // Семёнов В.К. — пт, вс

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, semenov, // Четверг — Семёнов В.К.
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));
        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, izmailov, // Понедельник — Измайлов К.В.
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, semenov, // Четверг — Семёнов В.К.
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, izmailov, // Суббота — Измайлов К.В.
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Проверить, что за понедельник вернулось одно занятие
        TreeMap<TimeOfDay, List<TrainingSession>> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        assertNotNull(mondaySessions);
        assertEquals(1, mondaySessions.size());
        List<TrainingSession> mondayList = mondaySessions.get(new TimeOfDay(13, 0));
        assertNotNull(mondayList);
        assertEquals(1, mondayList.size());
        assertEquals("Акробатика для детей", mondayList.getFirst().getGroup().getTitle());

        // Проверить, что за четверг вернулось два занятия в правильном порядке: сначала в 13:00, потом в 20:00
        TreeMap<TimeOfDay, List<TrainingSession>> thursdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        assertNotNull(thursdaySessions);
        assertEquals(2, thursdaySessions.size());
        assertEquals(13, thursdaySessions.firstKey().getHours());
        assertEquals(20, thursdaySessions.lastKey().getHours());

        // Проверить, что за вторник не вернулось занятий
        TreeMap<TimeOfDay, List<TrainingSession>> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        assertNotNull(tuesdaySessions);
        assertTrue(tuesdaySessions.isEmpty());
    }

    // ТЕСТ 3.
    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Измайлов", "К.", "В."); // Понедельник — Измайлов К.В.
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        // Проверить, что за понедельник в 13:00 вернулось одно занятие
        List<TrainingSession> sessions13 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        assertNotNull(sessions13);
        assertEquals(1, sessions13.size());

        // Проверить, что за понедельник в 14:00 не вернулось занятий
        List<TrainingSession> sessions14 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(14, 0));
        assertNull(sessions14);
    }

    // ТЕСТ 4. проверка нескольких занятий в одно время
    @Test
    void testMultipleTrainingSessionsAtSameTime() {
        Timetable timetable = new Timetable();

        Group group1 = new Group("Акробатика для начинающих", Age.ADULT, 90);
        Group group2 = new Group("Гимнастика для взрослых", Age.ADULT, 60);
        Coach coach = new Coach("Измайлов", "К.", "В."); // Среда — Измайлов К.В.

        TrainingSession session1 = new TrainingSession(group1, coach, DayOfWeek.WEDNESDAY, new TimeOfDay(18, 0));
        TrainingSession session2 = new TrainingSession(group2, coach, DayOfWeek.WEDNESDAY, new TimeOfDay(18, 0));

        timetable.addNewTrainingSession(session1);
        timetable.addNewTrainingSession(session2);

        TreeMap<TimeOfDay, List<TrainingSession>> wednesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.WEDNESDAY);
        assertNotNull(wednesdaySessions);
        assertEquals(1, wednesdaySessions.size()); // Одно и то же время
        List<TrainingSession> sessions18 = wednesdaySessions.get(new TimeOfDay(18, 0));
        assertNotNull(sessions18);
        assertEquals(2, sessions18.size()); // Два занятия в одном времени
    }

    // ТЕСТ 5. проверка занятий на разных днях
    @Test
    void testTrainingSessionsAcrossMultipleDays() {
        Timetable timetable = new Timetable();
        Coach izmailov = new Coach("Измайлов", "К.", "В."); // пн, ср, сб
        Coach semenov = new Coach("Семёнов", "В.", "К."); // пт, вс

        // Добавляем занятия на разные дни
        timetable.addNewTrainingSession(new TrainingSession(
                new Group("Бокс", Age.ADULT, 60), izmailov, DayOfWeek.MONDAY, new TimeOfDay(10, 0))); // Понедельник — Измайлов
        timetable.addNewTrainingSession(new TrainingSession(
                new Group("Силовая", Age.ADULT, 45), semenov, DayOfWeek.FRIDAY, new TimeOfDay(17, 0))); // Пятница — Семёнов
        timetable.addNewTrainingSession(new TrainingSession(
                new Group("ММА", Age.ADULT, 90), izmailov, DayOfWeek.SATURDAY, new TimeOfDay(18, 0))); // Суббота — Измайлов


        // Проверяем каждый день с занятиями
        TreeMap<TimeOfDay, List<TrainingSession>> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        assertNotNull(mondaySessions);
        assertEquals(1, mondaySessions.size());
        assertEquals(10, mondaySessions.firstKey().getHours());

        TreeMap<TimeOfDay, List<TrainingSession>> fridaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.FRIDAY);
        assertNotNull(fridaySessions);
        assertEquals(1, fridaySessions.size());
        assertEquals(17, fridaySessions.firstKey().getHours());

        TreeMap<TimeOfDay, List<TrainingSession>> saturdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.SATURDAY);
        assertNotNull(saturdaySessions);
        assertEquals(1, saturdaySessions.size());
        assertEquals(18, saturdaySessions.firstKey().getHours());

        // Проверяем пустые дни (без занятий)
        TreeMap<TimeOfDay, List<TrainingSession>> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        assertNotNull(tuesdaySessions);
        assertTrue(tuesdaySessions.isEmpty());

        TreeMap<TimeOfDay, List<TrainingSession>> thursdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        assertNotNull(thursdaySessions);
        assertTrue(thursdaySessions.isEmpty());

        TreeMap<TimeOfDay, List<TrainingSession>> sundaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.SUNDAY);
        assertNotNull(sundaySessions);
        assertTrue(sundaySessions.isEmpty());
    }

    // ТЕСТ 6. проверка добавления одинаковых занятий
    @Test
    void testDuplicateTrainingSessions() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для начинающих", Age.ADULT, 90);
        Coach coach = new Coach("Измайлов", "К.", "В."); // Среда — Измайлов К.В.

        TrainingSession duplicateSession = new TrainingSession(group, coach,
                DayOfWeek.WEDNESDAY, new TimeOfDay(18, 0));

        // Добавляем одно и то же занятие дважды
        timetable.addNewTrainingSession(duplicateSession);
        timetable.addNewTrainingSession(duplicateSession);

        // Получаем расписание на среду
        TreeMap<TimeOfDay, List<TrainingSession>> wednesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.WEDNESDAY);
        assertNotNull(wednesdaySessions);
        assertEquals(1, wednesdaySessions.size()); // Один временной слот (18:00)

        List<TrainingSession> sessionsAt18 = wednesdaySessions.get(new TimeOfDay(18, 0));
        assertNotNull(sessionsAt18);
        assertEquals(2, sessionsAt18.size()); // Два одинаковых занятия в списке

        // Дополнительно проверяем, что оба элемента в списке — это одна и та же ссылка на объект
        assertSame(duplicateSession, sessionsAt18.get(0));
        assertSame(duplicateSession, sessionsAt18.get(1));
    }

    // ТЕСТ 7. Базовый случай: один тренер, несколько тренировок
    @Test
    void testGetCountByCoaches_SingleCoachMultipleSessions() {
        Timetable timetable = new Timetable();

        Group groupAcrobaticIntern = new Group("Акробатика для начинающих", Age.ADULT, 90);
        Group groupBoxProfi = new Group("Бокс", Age.ADULT, 60);
        Group groupStrengthProfi = new Group("Силовая", Age.ADULT, 45);

        Coach izmailov = new Coach("Измайлов", "К.", "В."); // пн, ср, сб
        Coach semenov = new Coach("Семёнов", "В.", "К."); // пт, вс

        timetable.addNewTrainingSession(new TrainingSession(
                groupBoxProfi, izmailov, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupBoxProfi, izmailov, DayOfWeek.MONDAY, new TimeOfDay(14, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupBoxProfi, izmailov, DayOfWeek.WEDNESDAY, new TimeOfDay(15, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupAcrobaticIntern, semenov, DayOfWeek.FRIDAY, new TimeOfDay(11, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupAcrobaticIntern, semenov, DayOfWeek.SUNDAY, new TimeOfDay(10, 0)));

        TreeMap<Coach, Integer> countCoaches = timetable.getCountByCoaches();

        // Базовые проверки
        assertNotNull(countCoaches);
        assertEquals(2, countCoaches.size()); // 2 записи (2 тренера)

        // Проверка точных значений для каждого тренера
        assertTrue(countCoaches.containsKey(izmailov));
        assertTrue(countCoaches.containsKey(semenov));

        assertEquals(3, countCoaches.get(izmailov),
                "Тренер Измайлов должен вести 3 тренировки");
        assertEquals(2, countCoaches.get(semenov),
                "Тренер Семёнов должен вести 2 тренировки");

        // Проверка сортировки по убыванию количества тренировок
        List<Coach> coachesInOrder = new ArrayList<>(countCoaches.keySet());

        // Первый в списке — тренер с наибольшим количеством тренировок
        assertEquals(izmailov, coachesInOrder.get(0),
                "Первым в отсортированной карте должен быть Измайлов (3 тренировки)");

        // Второй — с меньшим количеством
        assertEquals(semenov, coachesInOrder.get(1),
                "Вторым в отсортированной карте должен быть Семёнов (2 тренировки)");

        // Дополнительная проверка: убедиться, что нет других тренеров
        assertEquals(2, coachesInOrder.size(),
                "В карте должны быть только 2 тренера");
    }

    // ТЕСТ 8. Несколько тренеров с разным количеством тренировок
    @Test
    void testGetCountByCoaches_MultipleCoachesDifferentCounts() {
        Timetable timetable = new Timetable();

        Group groupAcrobaticIntern = new Group("Акробатика для начинающих", Age.ADULT, 90);
        Group groupBoxProfi = new Group("Бокс", Age.ADULT, 60);
        Group groupStrengthProfi = new Group("Силовая", Age.ADULT, 45);

        Coach izmailov = new Coach("Измайлов", "К.", "В."); // пн, ср, сб
        Coach semenov = new Coach("Семёнов", "В.", "К."); // пт, вс
        Coach terzi = new Coach("Терзи", "И.", "В."); // вт, чт
        Coach sergeev = new Coach("Сергеев", "М.", "А."); // пн, вт

        timetable.addNewTrainingSession(new TrainingSession(
                groupBoxProfi, izmailov, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupBoxProfi, semenov, DayOfWeek.SUNDAY, new TimeOfDay(14, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupBoxProfi, terzi, DayOfWeek.THURSDAY, new TimeOfDay(15, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupAcrobaticIntern, terzi, DayOfWeek.THURSDAY, new TimeOfDay(11, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupStrengthProfi, sergeev, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupStrengthProfi, sergeev, DayOfWeek.TUESDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(
                groupStrengthProfi, sergeev, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));

        TreeMap<Coach, Integer> countCoaches = timetable.getCountByCoaches();

        // Базовые проверки
        assertNotNull(countCoaches);
        // Для этого добавлена проверка фамилии
        assertEquals(4, countCoaches.size(), "Должно быть 4 уникальных тренера");

        // Проверка точных значений для каждого тренера
        assertTrue(countCoaches.containsKey(izmailov), "Карта должна содержать тренера Измайлова");
        assertTrue(countCoaches.containsKey(semenov), "Карта должна содержать тренера Семёнова");
        assertTrue(countCoaches.containsKey(terzi), "Карта должна содержать тренера Терзи");
        assertTrue(countCoaches.containsKey(sergeev), "Карта должна содержать тренера Сергеева");

        assertEquals(1, countCoaches.get(izmailov),
                "Тренер Измайлов должен вести 1 тренировку");
        assertEquals(1, countCoaches.get(semenov),
                "Тренер Семёнов должен вести 1 тренировку");
        assertEquals(2, countCoaches.get(terzi),
                "Тренер Терзи должен вести 2 тренировки");
        assertEquals(3, countCoaches.get(sergeev),
                "Тренер Сергеев должен вести 3 тренировки");

        // Проверка сортировки по убыванию количества тренировок
        List<Coach> coachesInOrder = new ArrayList<>(countCoaches.keySet());

        // Первый в списке — тренер с наибольшим количеством тренировок (Сергеев: 3)
        assertEquals(sergeev, coachesInOrder.get(0),
                "Первым в отсортированной карте должен быть Сергеев (3 тренировки)");

        // Второй — Терзи (2 тренировки)
        assertEquals(terzi, coachesInOrder.get(1),
                "Вторым в отсортированной карте должен быть Терзи (2 тренировки)");

        // Третий и четвёртый — Измайлов и Семёнов (по 1 тренировке)
        // При равной частоте порядок определяется компаратором ключей TreeMap
        Set<Coach> lastTwo = new HashSet<>(coachesInOrder.subList(2, 4));
        assertTrue(lastTwo.contains(izmailov),
                "Измайлов должен быть среди тренеров с 1 тренировкой");
        assertTrue(lastTwo.contains(semenov),
                "Семёнов должен быть среди тренеров с 1 тренировкой");

        // Дополнительная проверка: убедиться, что нет других тренеров
        assertEquals(4, coachesInOrder.size(),
                "В карте должны быть только 4 тренера");
    }

    // ТЕСТ 9. Крайние случаи: пустое расписание
    @Test
    void testGetCountByCoaches_EmptyTimetableReturnsEmptyMap() {
        // Пустое расписание
        Timetable timetable = new Timetable();

        // Вызываем метод для получения статистики по тренерам
        TreeMap<Coach, Integer> countCoaches = timetable.getCountByCoaches();

        // Базовые проверки
        assertNotNull(countCoaches, "Результат не должен быть null");
        assertEquals(0, countCoaches.size(), "Размер TreeMap должен быть 0 для пустого расписания");

        // Карта действительно пуста
        assertTrue(countCoaches.isEmpty(), "TreeMap должна быть пустой");

        // Проверка, что нет никаких тренеров
        assertEquals(0, countCoaches.keySet().size(), "Множество ключей должно быть пустым");

        // Проверка, что нет никаких значений (количеств тренировок)
        assertEquals(0, countCoaches.values().size(), "Множество значений должно быть пустым");
    }
}
