package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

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

        List<CoachCountSession> countCoaches = timetable.getCountByCoaches();

        // Базовые проверки
        assertNotNull(countCoaches, "Результат не должен быть null");
        assertEquals(2, countCoaches.size(), "Должно быть 2 тренера в результате");

        // Находим объекты CoachCountSession для каждого тренера
        CoachCountSession izmailovSession = null;
        CoachCountSession semenovSession = null;

        for (CoachCountSession session : countCoaches) {
            if (session.getCoach().equals(izmailov)) {
                izmailovSession = session;
            } else if (session.getCoach().equals(semenov)) {
                semenovSession = session;
            }
        }

        // Проверки для Измайлова
        assertNotNull(izmailovSession, "Тренер Измайлов должен присутствовать в результате");
        assertEquals(3, izmailovSession.getCountSession(),
                "Тренер Измайлов должен вести 3 тренировки");

        // Проверки для Семёнова
        assertNotNull(semenovSession, "Тренер Семёнов должен присутствовать в результате");
        assertEquals(2, semenovSession.getCountSession(),
                "Тренер Семёнов должен вести 2 тренировки");

        // Проверка сортировки по убыванию количества тренировок
        assertEquals(izmailovSession, countCoaches.get(0),
                "Первым в отсортированном списке должен быть Измайлов (3 тренировки)");
        assertEquals(semenovSession, countCoaches.get(1),
                "Вторым в отсортированном списке должен быть Семёнов (2 тренировки)");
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

        List<CoachCountSession> countCoaches = timetable.getCountByCoaches();

        // Базовые проверки
        assertNotNull(countCoaches, "Результат не должен быть null");
        assertEquals(4, countCoaches.size(), "Должно быть 4 уникальных тренера");

        // Находим объекты CoachCountSession для каждого тренера
        CoachCountSession izmailovSession = null;
        CoachCountSession semenovSession = null;
        CoachCountSession terziSession = null;
        CoachCountSession sergeevSession = null;

        for (CoachCountSession session : countCoaches) {
            if (session.getCoach().equals(izmailov)) {
                izmailovSession = session;
            } else if (session.getCoach().equals(semenov)) {
                semenovSession = session;
            } else if (session.getCoach().equals(terzi)) {
                terziSession = session;
            } else if (session.getCoach().equals(sergeev)) {
                sergeevSession = session;
            }
        }

        // Проверки для каждого тренера
        assertNotNull(izmailovSession, "Тренер Измайлов должен присутствовать в результате");
        assertEquals(1, izmailovSession.getCountSession(),
                "Тренер Измайлов должен вести 1 тренировку");

        assertNotNull(semenovSession, "Тренер Семёнов должен присутствовать в результате");
        assertEquals(1, semenovSession.getCountSession(),
                "Тренер Семёнов должен вести 1 тренировку");

        assertNotNull(terziSession, "Тренер Терзи должен присутствовать в результате");
        assertEquals(2, terziSession.getCountSession(),
                "Тренер Терзи должен вести 2 тренировки");

        assertNotNull(sergeevSession, "Тренер Сергеев должен присутствовать в результате");
        assertEquals(3, sergeevSession.getCountSession(),
                "Тренер Сергеев должен вести 3 тренировки");

        // Проверка сортировки по убыванию количества тренировок
        assertEquals(sergeevSession, countCoaches.get(0),
                "Первым в отсортированном списке должен быть Сергеев (3 тренировки)");
        assertEquals(terziSession, countCoaches.get(1),
                "Вторым в отсортированном списке должен быть Терзи (2 тренировки)");

        // Для последних двух тренеров (с одинаковым количеством тренировок) проверяем, что они присутствуют
        Set<Coach> lastTwoCoaches = new HashSet<>();
        lastTwoCoaches.add(countCoaches.get(2).getCoach());
        lastTwoCoaches.add(countCoaches.get(3).getCoach());

        assertTrue(lastTwoCoaches.contains(izmailov),
                "Измайлов должен быть среди тренеров с 1 тренировкой");
        assertTrue(lastTwoCoaches.contains(semenov),
                "Семёнов должен быть среди тренеров с 1 тренировкой");
    }

    // ТЕСТ 9. Крайние случаи: пустое расписание
    @Test
    void testGetCountByCoaches_EmptyTimetableReturnsEmptyList() {
        // Пустое расписание
        Timetable timetable = new Timetable();

        // Вызываем метод для получения статистики по тренерам
        List<CoachCountSession> countCoaches = timetable.getCountByCoaches();

        // Базовые проверки
        assertNotNull(countCoaches, "Результат не должен быть null");
        assertEquals(0, countCoaches.size(), "Размер List должен быть 0 для пустого расписания");
        assertTrue(countCoaches.isEmpty(), "List должна быть пустой");

        // Дополнительная проверка: убедимся, что нет никаких элементов в списке
        assertTrue(countCoaches.isEmpty(),
                "В списке не должно быть ни одного элемента");
    }
}
